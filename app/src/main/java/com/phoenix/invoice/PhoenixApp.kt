package com.phoenix.invoice

import android.app.Application
import com.phoenix.invoice.data.db.AppDatabase
import com.phoenix.invoice.data.repository.InvoiceRepository

class PhoenixApp : Application() {

    val database   by lazy { AppDatabase.getInstance(this) }
    val repository by lazy { InvoiceRepository(database) }

    companion object {
        lateinit var instance: PhoenixApp
            private set
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }
}
