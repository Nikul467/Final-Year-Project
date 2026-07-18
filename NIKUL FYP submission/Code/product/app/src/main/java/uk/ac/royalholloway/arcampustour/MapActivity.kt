package uk.ac.royalholloway.arcampustour

import android.os.Bundle
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity


class MapActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map)

        // Enable the back button in the action bar
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Campus Map"

    }

    // Handle the back button click
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish() // Close this activity and go back
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}