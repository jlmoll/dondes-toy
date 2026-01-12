package io.ionic.starter

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import android.content.Context

@RunWith(AndroidJUnit4::class)
class LocationDbHelperTest {

    private lateinit var dbHelper: LocationDbHelper
    private lateinit var context: Context

    @Before
    fun setUp() {
        context = InstrumentationRegistry.getInstrumentation().targetContext
        dbHelper = LocationDbHelper(context)
        // Ensure clean state
        context.deleteDatabase(LocationDbHelper.DATABASE_NAME)
    }

    @After
    fun tearDown() {
        dbHelper.close()
    }

    @Test
    fun testInsertLocation() {
        val lat = 37.7749
        val lng = -122.4194

        val id = dbHelper.insertLocation(lat, lng)
        assertTrue("Insert should return valid ID", id > 0)

        val db = dbHelper.readableDatabase
        val cursor = db.query(
            LocationDbHelper.TABLE_NAME,
            null,
            "${LocationDbHelper.COLUMN_ID} = ?",
            arrayOf(id.toString()),
            null,
            null,
            null
        )

        assertTrue(cursor.moveToFirst())
        
        val storedLat = cursor.getDouble(cursor.getColumnIndexOrThrow(LocationDbHelper.COLUMN_LATITUDE))
        val storedLng = cursor.getDouble(cursor.getColumnIndexOrThrow(LocationDbHelper.COLUMN_LONGITUDE))
        val timestamp = cursor.getLong(cursor.getColumnIndexOrThrow(LocationDbHelper.COLUMN_TIMESTAMP))

        assertEquals(lat, storedLat, 0.0001)
        assertEquals(lng, storedLng, 0.0001)
        assertTrue(timestamp > 0)

        cursor.close()
    }
}
