package uk.ac.royalholloway.arcampustour

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.util.Log
import android.view.HapticFeedbackConstants
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.ar.core.ArCoreApk
import com.google.ar.core.AugmentedImage
import com.google.ar.core.AugmentedImageDatabase
import com.google.ar.core.Config
import com.google.ar.core.TrackingState
import com.google.ar.core.exceptions.UnavailableUserDeclinedInstallationException
import com.google.ar.sceneform.ux.ArFragment
import java.io.IOException
import java.util.Locale
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import androidx.core.app.ActivityCompat
import androidx.core.view.isVisible
import androidx.core.net.toUri

data class BuildingInfo(val title: String, val body: String, val url: String, val imageResId: Int)

/**
 * [MainActivity] serves as the primary controller for the AR Campus Tour.
 *
 * It has three major subsystems:
 * 1. Augmented Reality: Utilizing Google ARCore to track and recognize campus landmarks.
 * 2. Geospatial Mapping: Integrating Google Maps API to provide a hybrid 2D/3D navigation HUD.
 * 3. Accessibility: Implementing a Text-to-Speech (TTS) engine for automated audio guides.
 *
 * This class follows the Separation of Concerns principle by delegating UI transitions to [UIManager]
 * and data management to [BuildingRepository].
 */
class MainActivity : AppCompatActivity(),OnMapReadyCallback, TextToSpeech.OnInitListener {

    private val cameraPermission = Manifest.permission.CAMERA
    private val tag = "MainActivity"

    // --- Views ---
    private lateinit var menuContainer: View
    private lateinit var openCameraButton: Button
    private lateinit var arContainer: View
    private lateinit var infoCard: CardView
    private lateinit var infoTitle: TextView
    private lateinit var infoBody: TextView
    private lateinit var infoButton: Button
    private lateinit var helpButton: ImageButton
    private lateinit var infoImage: ImageView
    private lateinit var btnListen: ImageButton
    private lateinit var btnShare: Button

    private var arFragment: ArFragment? = null
    private var mUserRequestedInstall = true
    private var activeBuildingName: String? = null
    private lateinit var tts: TextToSpeech
    private var googleMap: GoogleMap? = null

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            openARIfPossible()
        } else {
            Toast.makeText(this, "Camera permission is required for AR", Toast.LENGTH_LONG).show()
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize Text-To-Speech
        tts = TextToSpeech(this, this)

        // Initialize UI Elements (Views)
        val mapContainerCard = findViewById<View>(R.id.mapContainerCard)
        val btnOpenMap = findViewById<ImageButton>(R.id.btnOpenMap)
        val btnCloseMap = findViewById<View>(R.id.btnCloseMap)
        val btnOpenMapCard = findViewById<View>(R.id.btnOpenMapCard)

        menuContainer = findViewById(R.id.menuContainer)
        openCameraButton = findViewById(R.id.openCameraButton)
        helpButton = findViewById(R.id.helpButton)
        arContainer = findViewById(R.id.arFragmentContainer)

        // Info Card Views
        infoCard = findViewById(R.id.infoCard)
        infoTitle = infoCard.findViewById(R.id.infoTitle)
        infoBody = infoCard.findViewById(R.id.infoBody)
        infoButton = infoCard.findViewById(R.id.infoButton)
        infoImage = infoCard.findViewById(R.id.infoImage)
        btnListen = infoCard.findViewById(R.id.btnListen)
        btnShare = infoCard.findViewById(R.id.btnShare)

        // Set initial visibilities (Clean start)
        infoCard.visibility = View.GONE
        mapContainerCard.visibility = View.GONE
        btnOpenMapCard.visibility = View.GONE

        // MAP OVERLAY LOGIC (Using UIManager)
        btnOpenMap.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            UIManager.fadeIn(mapContainerCard)
            btnOpenMapCard.visibility = View.GONE
        }

        btnCloseMap.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            UIManager.fadeOut(mapContainerCard) {
                btnOpenMapCard.visibility = View.VISIBLE
            }
        }

        // Initialize Map Fragment
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.mini_map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        // START AR TOUR BUTTON LOGIC (Using UIManager)
        openCameraButton.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)

            // Switch screen states
            menuContainer.visibility = View.GONE
            arContainer.visibility = View.VISIBLE

            // Show the map HUD icon
            UIManager.fadeIn(btnOpenMapCard, 500)

            // Permission & Session check
            handleARStartSequence()
        }

        // HELP BUTTON LOGIC
        helpButton.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            showHelpDialog()
        }
    }

    private fun handleARStartSequence() {
        if (ContextCompat.checkSelfPermission(this, cameraPermission) == PackageManager.PERMISSION_GRANTED) {
            openARIfPossible()
        } else {
            requestCameraPermission()
        }
    }

    /**
     * Handles the initialization of the [TextToSpeech] engine.
     * Sets the locale to [Locale.UK] to provide audio for the RHUL campus.
     */
    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            // Set to UK English
            val result = tts.setLanguage(Locale.UK)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.e(tag, "TTS Language is not supported")
            }
        } else {
            Log.e(tag, "TTS Initialization Failed!")
        }
    }

    override fun onMapReady(map: GoogleMap) {
        this.googleMap = map

        // SET REAL LIFE VIEW (Satellite with Labels)
        googleMap?.mapType = GoogleMap.MAP_TYPE_HYBRID

        val rhul = LatLng(51.4264, -0.5571)
        googleMap?.moveCamera(CameraUpdateFactory.newLatLngZoom(rhul, 16f))

        setupMapLocation()
    }

    private fun setupMapLocation() {
        // Double-check permissions before enabling the blue dot
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            googleMap?.isMyLocationEnabled = true
            googleMap?.uiSettings?.isMyLocationButtonEnabled = false
        } else {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 100)
        }
    }

    private fun showHelpDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle("How to use AR Tour")
            .setIcon(android.R.drawable.ic_menu_help)
            .setMessage(
                "1. Tap 'Start AR Tour' and allow camera access.\n\n" +
                        "2. Point your camera at a campus building or its sign.\n\n" +
                        "3. Wait a moment for the building to be recognized.\n\n" +
                        "4. An information card will automatically pop up!\n\n" +
                        "Tip: You can tap 'View 2D Map' anytime to see the full campus layout."
            )
            .setPositiveButton("Got it!") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    override fun onResume() {
        super.onResume()
        if (arContainer.isVisible) {
            try {
                if (mUserRequestedInstall) {
                    openARIfPossible()
                }
            } catch (e: UnavailableUserDeclinedInstallationException) {
                Log.e(tag, "ARCore installation is required: ${e.message}")
                finish()
            }
        }
    }

    private fun requestCameraPermission() {
        requestPermissionLauncher.launch(cameraPermission)
    }

    private fun openARIfPossible() {
        val availability = ArCoreApk.getInstance().checkAvailability(this)
        when (availability) {
            ArCoreApk.Availability.SUPPORTED_INSTALLED -> showArFragment()
            ArCoreApk.Availability.SUPPORTED_NOT_INSTALLED,
            ArCoreApk.Availability.SUPPORTED_APK_TOO_OLD -> {
                try {
                    mUserRequestedInstall = true
                    ArCoreApk.getInstance().requestInstall(this, true)
                } catch (e: Exception) {
                    Log.e(tag, "Failed to request ARCore install", e)
                }
            }
            ArCoreApk.Availability.UNSUPPORTED_DEVICE_NOT_CAPABLE -> {
                Toast.makeText(this, "ARCore not supported on this device", Toast.LENGTH_LONG).show()
            }
            else -> Toast.makeText(this, "Failed to check ARCore availability", Toast.LENGTH_LONG).show()
        }
    }

    private fun showArFragment() {
        arContainer.visibility = View.VISIBLE
        menuContainer.visibility = View.GONE

        arFragment = supportFragmentManager.findFragmentById(R.id.arFragmentContainer) as? ArFragment
        if (arFragment == null) return

        arFragment?.instructionsController?.isEnabled = false

        if (!setupAugmentedImages(arFragment!!)) {
            Toast.makeText(this, "Failed to load image database", Toast.LENGTH_LONG).show()
            return
        }

        arFragment!!.arSceneView.scene.addOnUpdateListener { onUpdateFrame() }
    }

    private fun setupAugmentedImages(arFragment: ArFragment): Boolean {
        val session = arFragment.arSceneView.session ?: return false
        val config = session.config
        config.focusMode = Config.FocusMode.AUTO
        config.updateMode = Config.UpdateMode.LATEST_CAMERA_IMAGE

        try {
            assets.open("augmented_images.imgdb").use { fis ->
                config.augmentedImageDatabase = AugmentedImageDatabase.deserialize(session, fis)
            }
        } catch (e: IOException) {
            Log.e(tag, "ARCore Error: ${e.message}")
        }
        session.configure(config)
        return true
    }
    /**
     * Per-frame update listener for the AR Scene.
     * Extracts [AugmentedImage] trackables from the current ARFrame and matches them
     * against the [BuildingRepository].
     */
    private fun onUpdateFrame() {
        val frame = arFragment?.arSceneView?.arFrame ?: return
        val augmentedImages = frame.getUpdatedTrackables(AugmentedImage::class.java)

        // Using Kotlin's firstOrNull to find the currently tracked image
        val activeImage = augmentedImages.firstOrNull { it.trackingState == TrackingState.TRACKING }

        if (activeImage != null) {
            // If we found a tracked image and it's different from the current one
            if (activeBuildingName != activeImage.name) {
                activeBuildingName = activeImage.name

                // Call the Repository (Separation of Concerns)
                BuildingRepository.getBuildingData(activeImage.name)?.let { info ->
                    showBuildingInfo(info)
                }
            }
        } else if (activeBuildingName != null) {
            // No image in view, but we were previously showing one
            hideBuildingInfo()
        }
    }

    /**
     * Updates the UI to display information for a specific recognized building.
     * Uses [UIManager] for animations.
     * * @param info The data object containing the building's metadata.
     */
    private fun showBuildingInfo(info: BuildingInfo) {
        // Tactile Handshake: Confirm recognition with a haptic pulse
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            infoCard.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
        }

        // Set UI content from Data Class
        infoTitle.text = info.title
        infoBody.text = info.body
        infoImage.setImageResource(info.imageResId)

        // Setup Audio Guide (TTS) Button
        btnListen.setOnClickListener {
            if (tts.isSpeaking) {
                tts.stop()
            } else {
                // Using QUEUE_FLUSH to interrupt any existing speech
                tts.speak(info.body, TextToSpeech.QUEUE_FLUSH, null, "")
                Toast.makeText(this, "Playing Audio Guide...", Toast.LENGTH_SHORT).show()
            }
        }

        // Setup Share Button
        btnShare.setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "AR Campus Tour")
                putExtra(Intent.EXTRA_TEXT, "I just discovered the ${info.title} at Royal Holloway! \n\nCheck it out: ${info.url}")
            }
            startActivity(Intent.createChooser(shareIntent, "Share via"))
        }

        // Setup Read More Button with Error Handling
        infoButton.setOnClickListener {
            try {
                val intent = Intent(Intent.ACTION_VIEW, info.url.toUri())
                startActivity(intent)
            } catch (e: Exception) {
                Log.e(tag, "Unable to open the browser. Please check your internet connection.: ${e.message}")
            }
        }

        // Setup Close Button
        val btnCloseCard = findViewById<ImageButton>(R.id.btnCloseCard)
        btnCloseCard.setOnClickListener {
            tts.stop()
            UIManager.fadeOut(infoCard) {
                // Reset tracking so the user can re-trigger the same building if they want
                activeBuildingName = null
            }
            Toast.makeText(this, "Scanning for next building...", Toast.LENGTH_SHORT).show()
        }

        // Transition: Slide the card up into view
        UIManager.slideUp(infoCard)
    }

    private fun hideBuildingInfo() {
        activeBuildingName = null

        // Stop the audio guide immediately if the user looks away
        if (tts.isSpeaking) {
            tts.stop()
        }

        // Clear listeners to avoid memory leaks or accidental clicks during transitions
        infoButton.setOnClickListener(null)
        btnListen.setOnClickListener(null)
        btnShare.setOnClickListener(null)

        // Transition: Fade out the card
        UIManager.fadeOut(infoCard)
    }

    /**
     * Safely releases hardware resources.
     * Shutdown of the TTS engine is critical to prevent memory leaks in the Android OS.
     */
    override fun onDestroy() {
        if (tts.isSpeaking) {
            tts.stop()
        }
        tts.shutdown()
        super.onDestroy()
    }
}