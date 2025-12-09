package com.bvr.prak8_350

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bvr.prak8_350.databinding.ItemBookBinding

class BookAdapter(
    private var books: List<Book>,
    private val editListener: (Book) -> Unit,
    private val checkListener: (Book, Boolean) -> Unit,
    private val deleteListener: (Book) -> Unit
) : RecyclerView.Adapter<BookAdapter.BookViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookViewHolder {
        val binding = ItemBookBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BookViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BookViewHolder, position: Int) {
        holder.bind(books[position])
    }

    override fun getItemCount() = books.size

    inner class BookViewHolder(private val binding: ItemBookBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(book: Book) {
            binding.tvTitle.text = book.title
            binding.tvDescription.text = book.description
            binding.tvRelease.text = book.releaseDate

            // Set initial state without triggering listener
            binding.checkbox.setOnCheckedChangeListener(null)
            binding.checkbox.isChecked = book.isChecked
            updateTextStyle(book.isChecked)

            // Listen for user actions
            binding.root.setOnClickListener {
                if (adapterPosition != RecyclerView.NO_POSITION) {
                    editListener(books[adapterPosition])
                }
            }

            binding.ivDelete.setOnClickListener {
                if (adapterPosition != RecyclerView.NO_POSITION) {
                    deleteListener(books[adapterPosition])
                }
            }

            binding.checkbox.setOnCheckedChangeListener { _, isChecked ->
                if (adapterPosition != RecyclerView.NO_POSITION) {
                    checkListener(books[adapterPosition], isChecked)
                }
            }
        }

        private fun updateTextStyle(isChecked: Boolean) {
            val titlePaintFlags = if (isChecked) binding.tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG else binding.tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            val descPaintFlags = if (isChecked) binding.tvDescription.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG else binding.tvDescription.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            binding.tvTitle.paintFlags = titlePaintFlags
            binding.tvDescription.paintFlags = descPaintFlags
        }
    }
}