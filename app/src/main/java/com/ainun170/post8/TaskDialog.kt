package com.ainun170.post8

import android.app.DatePickerDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.ainun170.post8.databinding.DialogAddTaskBinding
import com.google.firebase.database.DatabaseReference
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class TaskDialog(
    private val context: Context,
    private val tasksRef: DatabaseReference,
    private val taskToEdit: Task? = null
) {
    fun show() {

        val dialogBinding = DialogAddTaskBinding.inflate(LayoutInflater.from(context))

        dialogBinding.tvDialogTitle.text = if (taskToEdit == null) "Tambah Tugas Baru" else "Edit Tugas"

        taskToEdit?.let {
            dialogBinding.etTitle.setText(it.title)
            dialogBinding.etDescription.setText(it.description)
            dialogBinding.etDeadline.setText(it.deadline)
        }

        val builder = AlertDialog.Builder(context)
            .setView(dialogBinding.root) // Set custom view ke dialog

        val dialog = builder.create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogBinding.btnSave.setOnClickListener {
            val title = dialogBinding.etTitle.text.toString().trim()
            val description = dialogBinding.etDescription.text.toString().trim()
            val deadline = dialogBinding.etDeadline.text.toString().trim()

            if (title.isEmpty()) {
                Toast.makeText(context, "Judul tugas tidak boleh kosong!", Toast.LENGTH_SHORT).show()
            } else {
                saveOrUpdateTask(title, description, deadline)
                dialog.dismiss()
            }
        }

        dialogBinding.btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        setupDatePicker(dialogBinding)

        dialog.show()
    }

    private fun saveOrUpdateTask(title: String, description: String, deadline: String) {
        val taskId = taskToEdit?.id ?: tasksRef.push().key!!
        val task = Task(taskId, title, description, deadline, taskToEdit?.isCompleted ?: false)

        tasksRef.child(taskId).setValue(task)
            .addOnSuccessListener {
                val message = if (taskToEdit == null) "Tugas berhasil ditambahkan" else "Tugas berhasil diperbarui"
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(context, "Gagal menyimpan: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }
    private fun setupDatePicker(dialogBinding: DialogAddTaskBinding) {
        dialogBinding.etDeadline.setOnClickListener {
            val calendar = Calendar.getInstance()

            val datePickerDialog = DatePickerDialog(
                context,
                { _, year, month, dayOfMonth ->
                    val selectedDate = Calendar.getInstance()
                    selectedDate.set(year, month, dayOfMonth)
                    val dateFormat = SimpleDateFormat("d/M/yyyy", Locale.getDefault())
                    dialogBinding.etDeadline.setText(dateFormat.format(selectedDate.time))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            datePickerDialog.show()
        }
    }
}