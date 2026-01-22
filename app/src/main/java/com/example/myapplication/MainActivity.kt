package com.example.myapplication

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.adapter.NotificationAdapter
import com.example.myapplication.data.NotificationDatabase
import com.example.myapplication.data.NotificationEntity
import com.google.firebase.messaging.FirebaseMessaging
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "MainActivity"
    }

    private lateinit var tokenTextView: TextView
    private lateinit var copyTokenButton: Button
    private lateinit var notificationsRecyclerView: RecyclerView
    private lateinit var emptyStateTextView: TextView
    private lateinit var adapter: NotificationAdapter

    private var currentToken: String? = null

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            Log.d(TAG, "Notification permission granted")
        } else {
            Log.w(TAG, "Notification permission denied")
            Toast.makeText(this, "Notifications won't be shown without permission", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initViews()
        askNotificationPermission()
        fetchFcmToken()
        setupNotificationsList()
    }

    private fun initViews() {
        tokenTextView = findViewById(R.id.tokenTextView)
        copyTokenButton = findViewById(R.id.copyTokenButton)
        notificationsRecyclerView = findViewById(R.id.notificationsRecyclerView)
        emptyStateTextView = findViewById(R.id.emptyStateTextView)

        copyTokenButton.setOnClickListener {
            currentToken?.let { token ->
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText("FCM Token", token)
                clipboard.setPrimaryClip(clip)
                Toast.makeText(this, "Token copied to clipboard!", Toast.LENGTH_SHORT).show()
            } ?: run {
                Toast.makeText(this, "Token not available yet", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun askNotificationPermission() {
        // This is only necessary for API level >= 33 (TIRAMISU)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
                    PackageManager.PERMISSION_GRANTED -> {
                    // Permission already granted
                    Log.d(TAG, "Notification permission already granted")
                }
                shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) -> {
                    // Show rationale and request permission
                    Log.d(TAG, "Showing permission rationale")
                    AlertDialog.Builder(this)
                        .setTitle("Notification Permission Needed")
                        .setMessage("This app needs notification permission to show you push notifications from your backend.")
                        .setPositiveButton("Grant") { _, _ ->
                            requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        .setNegativeButton("Cancel", null)
                        .show()
                }
                else -> {
                    // Directly ask for the permission
                    Log.d(TAG, "Requesting notification permission")
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        } else {
            Log.d(TAG, "Android version < 13, no notification permission needed")
        }
    }

    private fun fetchFcmToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w(TAG, "Fetching FCM token failed", task.exception)
                tokenTextView.text = "Failed to get token: ${task.exception?.message}"
                return@addOnCompleteListener
            }

            // Get new FCM registration token
            val token = task.result
            currentToken = token

            // Log the token (you can copy it from Logcat)
            Log.d(TAG, "========================================")
            Log.d(TAG, "FCM TOKEN")
            Log.d(TAG, token)
            Log.d(TAG, "========================================")

            // Display the token
            tokenTextView.text = token
        }
    }

    private fun setupNotificationsList() {
        adapter = NotificationAdapter { notification ->
            showNotificationDetail(notification)
        }

        notificationsRecyclerView.layoutManager = LinearLayoutManager(this)
        notificationsRecyclerView.adapter = adapter

        // Observe notifications from database
        val database = NotificationDatabase.getDatabase(this)
        database.notificationDao().getAllNotifications().observe(this) { notifications ->
            adapter.submitList(notifications)

            if (notifications.isEmpty()) {
                emptyStateTextView.visibility = View.VISIBLE
                notificationsRecyclerView.visibility = View.GONE
            } else {
                emptyStateTextView.visibility = View.GONE
                notificationsRecyclerView.visibility = View.VISIBLE
            }
        }
    }

    private fun showNotificationDetail(notification: NotificationEntity) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_notification_detail, null)

        dialogView.findViewById<TextView>(R.id.dialogTitleTextView).text = notification.title ?: "No Title"
        dialogView.findViewById<TextView>(R.id.dialogBodyTextView).text = notification.body ?: "No Body"

        val dateFormat = SimpleDateFormat("EEEE, MMMM dd, yyyy 'at' HH:mm:ss", Locale.getDefault())
        dialogView.findViewById<TextView>(R.id.dialogTimeTextView).text =
            dateFormat.format(Date(notification.receivedAt))

        // Show additional data if present
        notification.data?.let { data ->
            dialogView.findViewById<TextView>(R.id.dataLabel).visibility = View.VISIBLE
            dialogView.findViewById<TextView>(R.id.dialogDataTextView).apply {
                visibility = View.VISIBLE
                text = data
            }
        }

        AlertDialog.Builder(this)
            .setTitle("Notification Details")
            .setView(dialogView)
            .setPositiveButton("Close", null)
            .show()
    }
}