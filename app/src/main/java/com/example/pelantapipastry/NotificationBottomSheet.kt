package com.example.pelantapipastry

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class NotificationBottomSheet : BottomSheetDialogFragment() {

    private lateinit var rvNotifications: RecyclerView
    private lateinit var tvEmpty: TextView
    private lateinit var btnMarkAllRead: MaterialButton
    private lateinit var btnClearHistory: TextView

    private lateinit var db: AppDatabase
    private val notificationList = mutableListOf<NotificationEntity>()
    private lateinit var adapter: NotificationAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_notification, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = AppDatabase.getDatabase(requireContext())

        rvNotifications = view.findViewById(R.id.rvNotifications)
        tvEmpty = view.findViewById(R.id.tvNotificationEmpty)
        btnMarkAllRead = view.findViewById(R.id.btnMarkAllRead)
        btnClearHistory = view.findViewById(R.id.btnClearHistory)

        rvNotifications.layoutManager = LinearLayoutManager(requireContext())
        adapter = NotificationAdapter(notificationList) { notification ->
            // Mark individual notification as read
            lifecycleScope.launch(Dispatchers.IO) {
                db.notificationDao().markAsRead(notification.id)
                loadNotifications()
            }
        }
        rvNotifications.adapter = adapter

        btnMarkAllRead.setOnClickListener {
            lifecycleScope.launch(Dispatchers.IO) {
                db.notificationDao().markAllAsRead()
                loadNotifications()
            }
        }

        btnClearHistory.setOnClickListener {
            lifecycleScope.launch(Dispatchers.IO) {
                db.notificationDao().clearAll()
                loadNotifications()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadNotifications()
    }

    private fun loadNotifications() {
        lifecycleScope.launch(Dispatchers.IO) {
            val list = db.notificationDao().getAllNotifications()
            withContext(Dispatchers.Main) {
                notificationList.clear()
                notificationList.addAll(list)
                adapter.notifyDataSetChanged()

                if (list.isEmpty()) {
                    tvEmpty.visibility = View.VISIBLE
                    rvNotifications.visibility = View.GONE
                } else {
                    tvEmpty.visibility = View.GONE
                    rvNotifications.visibility = View.VISIBLE
                }
            }
        }
    }
}
