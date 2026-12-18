package com.example

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.AccessKeyRepository
import com.example.data.PlaceholderAiRepository
import com.example.data.PriyaCommandAction
import com.example.data.PriyaDatabase
import com.example.data.resolveGeminiApiKey
import com.example.model.PriyaTeamRegistry
import com.example.model.UserSettings
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PriyaCoreTest {

    private lateinit var db: PriyaDatabase
    private lateinit var keyRepo: AccessKeyRepository
    private val aiRepo = PlaceholderAiRepository()

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            PriyaDatabase::class.java
        ).allowMainThreadQueries().build()
        keyRepo = AccessKeyRepository(db.priyaDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun accessKeyRejectsEmptyAndWrongKeys() = runTest {
        val emptyRes = keyRepo.validateAccessKey("", "")
        assertFalse(emptyRes.isValid)
        assertEquals("Empty Access Key", emptyRes.statusTitle)

        val wrongRes = keyRepo.validateAccessKey("WRONG-KEY-1234", "")
        assertFalse(wrongRes.isValid)
        assertEquals("Wrong Access Key", wrongRes.statusTitle)
    }

    @Test
    fun accessKeyIssuedCanLoginAndDeactivateAndExpire() = runTest {
        val issued = keyRepo.issueSubscriptionKey(planName = "Creator Pro", durationDays = 30)
        assertTrue(issued.keyCode.startsWith("PRIYA-"))

        val validRes = keyRepo.validateAccessKey(issued.keyCode.lowercase(), "")
        assertTrue(validRes.isValid)
        assertEquals("Creator Pro", validRes.planName)

        keyRepo.toggleKeyActive(issued.keyCode, false)
        val deactivatedRes = keyRepo.validateAccessKey(issued.keyCode, "")
        assertFalse(deactivatedRes.isValid)
        assertEquals("Key Deactivated", deactivatedRes.statusTitle)

        db.priyaDao().upsertAccessKey(
            issued.copy(active = true, expiresAtMillis = System.currentTimeMillis() - 60_000L)
        )
        val expiredRes = keyRepo.validateAccessKey(issued.keyCode, "")
        assertFalse(expiredRes.isValid)
        assertEquals("Access Key Expired", expiredRes.statusTitle)
    }

    @Test
    fun hindiCommandRoutingDoesNotEchoUserCommandAndAllAgentsHaveDistinctVoiceSlots() = runTest {
        val settings = UserSettings()

        val meetingRes = aiRepo.routeAndRespond(
            command = "Priya, sabhi team members ko bulao",
            settings = settings,
            agentConfigs = emptyMap(),
            recentHistory = emptyList()
        )
        assertEquals(PriyaCommandAction.StartTeamMeeting, meetingRes.action)
        assertEquals(PriyaTeamRegistry.ID_PRIYA, meetingRes.respondingAgentId)

        val ytOpenRes = aiRepo.routeAndRespond(
            command = "Priya, YouTube kholo",
            settings = settings,
            agentConfigs = emptyMap(),
            recentHistory = emptyList()
        )
        assertEquals(PriyaCommandAction.OpenYouTubeApp, ytOpenRes.action)
        assertEquals(PriyaTeamRegistry.ID_NISHA, ytOpenRes.respondingAgentId)

        val openEndedRes = aiRepo.routeAndRespond(
            command = "Mujhe next week ka content calendar batao",
            settings = settings,
            agentConfigs = emptyMap(),
            recentHistory = emptyList()
        )
        assertFalse(openEndedRes.replyText.contains("Mujhe next week ka content calendar batao"))
        assertFalse(openEndedRes.replyText.contains("Firebase", ignoreCase = true))

        val voiceSlots = PriyaTeamRegistry.allAgents.map { it.voiceSlotIndex }.toSet()
        assertEquals(8, voiceSlots.size)
        assertNotEquals(PriyaTeamRegistry.priya.pitchMultiplier, PriyaTeamRegistry.meera.pitchMultiplier)
        assertNotEquals(PriyaTeamRegistry.riya.pitchMultiplier, PriyaTeamRegistry.sana.pitchMultiplier)

        val resolvedFromUser = resolveGeminiApiKey(UserSettings(geminiApiKey = "AIzaTestUserKey"))
        assertEquals("AIzaTestUserKey", resolvedFromUser)
    }
}
