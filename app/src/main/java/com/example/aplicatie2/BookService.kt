package com.example.aplicatie2

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
import kotlin.concurrent.thread

class BookService : Service() {
    private var backgroundThread: Thread? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d("BookService", "Service started")

        // Start a background thread to perform work
        backgroundThread = thread(start = true) {
            try {
                Log.d("BookService", "Background thread started - Thread ID: ${Thread.currentThread().id}")

                // Simulate background work (e.g., caching, data sync)
                for (i in 1..5) {
                    Thread.sleep(2000) // Sleep for 2 seconds
                    Log.d("BookService", "Background task iteration $i on Thread ${Thread.currentThread().name}")
                }

                Log.d("BookService", "Background thread completed")
            } catch (e: InterruptedException) {
                Log.d("BookService", "Background thread interrupted")
            } finally {
                stopSelf() // Stop the service when work is done
            }
        }

        return START_NOT_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        backgroundThread?.interrupt()
        Log.d("BookService", "Service destroyed")
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
}
