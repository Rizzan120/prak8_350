package com.bvr.prak8_350

import android.app.DatePickerDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.Toast
import com.bvr.prak8_350.databinding.UploadDialogBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.DatabaseReference
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddBookDialog(
    private val context: Context,
    private val booksRef: DatabaseReference,
    private val bookToEdit: Book? = null
) {

    fun show() {
        val dialogBinding = UploadDialogBinding.inflate(LayoutInflater.from(context))

        // If editing, pre-fill the fields
        bookToEdit?.let {
            dialogBinding.editTextTitleBook.setText(it.title)
            dialogBinding.editTextDescription.setText(it.description)
            dialogBinding.editTextRelease.setText(it.releaseDate)
        }

        dialogBinding.editTextRelease.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePickerDialog = DatePickerDialog(
                context,
                { _, selectedYear, selectedMonth, selectedDay ->
                    val selectedCalendar = Calendar.getInstance()
                    selectedCalendar.set(selectedYear, selectedMonth, selectedDay)
                    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    dialogBinding.editTextRelease.setText(dateFormat.format(selectedCalendar.time))
                },
                year, month, day
            )
            datePickerDialog.show()
        }

        val title = if (bookToEdit == null) "Tambah Tugas Baru" else "Edit Tugas"
        val positiveButtonText = if (bookToEdit == null) "Tambah" else "Simpan"

        MaterialAlertDialogBuilder(context)
            .setTitle(title)
            .setView(dialogBinding.root)
            .setPositiveButton(positiveButtonText) { _, _ ->
                val bookTitle = dialogBinding.editTextTitleBook.text.toString()
                val description = dialogBinding.editTextDescription.text.toString()
                val release = dialogBinding.editTextRelease.text.toString()

                if (bookTitle.isEmpty() || description.isEmpty() || release.isEmpty()) {
                    Toast.makeText(context, "Isi semua data!", Toast.LENGTH_SHORT).show()
                } else {
                    saveDataToFirebase(bookTitle, description, release)
                }
            }
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun saveDataToFirebase(title: String, description: String, release: String) {
        val bookId = bookToEdit?.id ?: booksRef.push().key
        val newBook = Book(bookId, title, description, release, bookToEdit?.isChecked ?: false)

        bookId?.let {
            booksRef.child(it).setValue(newBook)
                .addOnSuccessListener {
                    val message = if (bookToEdit == null) "Data berhasil ditambah!" else "Data berhasil diperbarui!"
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener { error ->
                    Toast.makeText(context, error.message, Toast.LENGTH_SHORT).show()
                }
        }
    }
}
