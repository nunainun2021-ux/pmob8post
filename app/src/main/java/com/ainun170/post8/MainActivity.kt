package com.ainun170.post8

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MainActivity : AppCompatActivity() {

    private lateinit var rvTasks: RecyclerView
    private lateinit var layoutEmpty: LinearLayout
    private lateinit var fabAdd: FloatingActionButton
    private lateinit var taskAdapter: TaskAdapter
    private lateinit var database: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        rvTasks = findViewById(R.id.rvTasks)
        layoutEmpty = findViewById(R.id.layoutEmpty)
        fabAdd = findViewById(R.id.fabAdd)

        database = FirebaseDatabase.getInstance().getReference("tasks")

        setupRecyclerView()

        attachDatabaseReadListener()

        fabAdd.setOnClickListener {
            TaskDialog(this, database, null).show()
        }
    }

    private fun setupRecyclerView() {
        taskAdapter = TaskAdapter(
            mutableListOf(),
            onDeleteClick = { task ->
                database.child(task.id).removeValue()
                    .addOnSuccessListener {
                        Toast.makeText(this, "Tugas dihapus", Toast.LENGTH_SHORT).show()
                    }
            },
            onItemClick = { task ->
                TaskDialog(this, database, task).show()
            },
            onTaskCompleted = { task, isCompleted ->
                database.child(task.id).child("isCompleted").setValue(isCompleted)
            }
        )
        rvTasks.adapter = taskAdapter
    }

    private fun attachDatabaseReadListener() {
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<Task>()
                for (taskSnapshot in snapshot.children) {
                    val task = taskSnapshot.getValue(Task::class.java)
                    if (task != null) {
                        list.add(task)
                    }
                }
                val sortedList = list.sortedBy { it.isCompleted }
                taskAdapter.updateList(sortedList)

                updateUI(sortedList.isEmpty())
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Gagal memuat data: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun updateUI(isListEmpty: Boolean) {
        if (isListEmpty) {
            rvTasks.visibility = View.GONE
            layoutEmpty.visibility = View.VISIBLE
        } else {
            rvTasks.visibility = View.VISIBLE
            layoutEmpty.visibility = View.GONE
        }
    }
}