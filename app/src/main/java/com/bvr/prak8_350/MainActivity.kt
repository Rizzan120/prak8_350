package com.bvr.prak8_350

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import com.bvr.prak8_350.databinding.ActivityMainBinding
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var booksRef: DatabaseReference
    private lateinit var bookAdapter: BookAdapter
    private val books = mutableListOf<Book>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupDate()
        booksRef = FirebaseDatabase.getInstance().getReference("books")

        setupRecyclerView()
        updateEmptyViewVisibility()
        fetchData()
        setupAddButton()
    }

    private fun setupDate() {
        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("id", "ID"))
        val formattedDate = dateFormat.format(calendar.time)
        binding.tvSubtitle.text = formattedDate
    }

    private fun setupRecyclerView() {
        bookAdapter = BookAdapter(books,
            editListener = { book ->
                val dialog = AddBookDialog(this, booksRef, book)
                dialog.show()
            },
            checkListener = { book, isChecked ->
                // Optimistically update the UI
                book.isChecked = isChecked
                sortAndAnimateChanges()

                // Update Firebase in the background
                book.id?.let {
                    booksRef.child(it).child("isChecked").setValue(isChecked)
                }
            }, 
            deleteListener = { book ->
                book.id?.let { booksRef.child(it).removeValue() }
            }
        )
        binding.rvBooks.layoutManager = LinearLayoutManager(this)
        binding.rvBooks.adapter = bookAdapter
    }

    private fun updateEmptyViewVisibility() {
        binding.emptyView.visibility = if (books.isEmpty()) View.VISIBLE else View.GONE
        binding.rvBooks.visibility = if (books.isEmpty()) View.GONE else View.VISIBLE
    }

    private fun fetchData() {
        booksRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val newBooks = mutableListOf<Book>()
                snapshot.children.forEach { data ->
                    val book = data.getValue(Book::class.java)
                    book?.id = data.key
                    if (book != null) newBooks.add(book)
                }
                updateList(newBooks)
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun sortAndAnimateChanges() {
        val newSortedList = books.sortedBy { it.isChecked }
        updateList(newSortedList)
    }

    private fun updateList(newList: List<Book>) {
        val diffCallback = BookDiffCallback(books, newList)
        val diffResult = DiffUtil.calculateDiff(diffCallback)

        books.clear()
        books.addAll(newList)
        diffResult.dispatchUpdatesTo(bookAdapter)
        updateEmptyViewVisibility()
    }

    private fun setupAddButton() {
        binding.fabAddBooks.setOnClickListener {
            val dialog = AddBookDialog(this, booksRef)
            dialog.show()
        }
    }
}

class BookDiffCallback(
    private val oldList: List<Book>,
    private val newList: List<Book>
) : DiffUtil.Callback() {

    override fun getOldListSize(): Int = oldList.size
    override fun getNewListSize(): Int = newList.size

    override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        return oldList[oldItemPosition].id == newList[newItemPosition].id
    }

    override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        return oldList[oldItemPosition] == newList[newItemPosition]
    }
}
