package uk.ac.royalholloway.arcampustour

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.test.assertFalse


class BuildingDataTest {

    @Test
    fun testFoundersDataMapping() {
        // ARCore sees the marker name "founders_main"
        val data = BuildingRepository.getBuildingData("founders_main")

        // Check if the app pulls the right title
        assertEquals("Founder's Building", data?.title)
        // Check if the URL is correct
        assertTrue(data?.url?.contains("founder-s-building") == true)
    }

    @Test
    fun testLibraryDataMapping() {
        val data = BuildingRepository.getBuildingData("library")

        assertEquals("Emily Wilding Davison Building", data?.title)
    }

    @Test
    fun testUnknownMarkerReturnsNull() {
        // If ARCore glitches and sees a name not in your list
        val data = BuildingRepository.getBuildingData("random_garbage_string")

        // The app should return null, not crash
        assertNull(data)
    }

}