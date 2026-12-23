package ru.netology.nmedia.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import ru.netology.nmedia.R
import ru.netology.nmedia.adapter.OnInteractionListener
import ru.netology.nmedia.adapter.PostsAdapter
import ru.netology.nmedia.databinding.ActivityMainBinding
import ru.netology.nmedia.dto.Post
import ru.netology.nmedia.util.AndroidUtils
import ru.netology.nmedia.viewmodel.PostViewModel

class MainActivity : AppCompatActivity() {
    private val viewModel: PostViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val adapter = PostsAdapter(object : OnInteractionListener {
            override fun onEdit(post: Post) {
                viewModel.edit(post)
                binding.cancelEdit.setOnClickListener {
                    viewModel.save(content = post.content)
                    binding.editGroup.visibility = View.GONE
                    AndroidUtils.hideKeyboard(it)
                    binding.content.setText("")
                    binding.content.clearFocus()
                }
            }

            override fun onRemove(post: Post) {
                viewModel.removeById(post.id)
            }

            override fun onRepost(post: Post) {
                val intent = Intent().apply {
                    action = Intent.ACTION_SEND
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, post.content)
                }
                val chooser = Intent.createChooser(intent, getString(R.string.chooser_share_post))
                startActivity(chooser)

                viewModel.repostById(post.id)
            }

            override fun onLike(post: Post) {
                viewModel.likeById(post.id)
            }
        })
        binding.list.adapter = adapter
        viewModel.data.observe(this) { posts ->
            val newPost = posts.size > adapter.currentList.size && adapter.currentList.isNotEmpty()
            adapter.submitList(posts) {
                if (newPost) { binding.list.smoothScrollToPosition(0) }
            }
        }
        viewModel.edited.observe(this) { post ->
            if (post.id != 0L) {
                with (binding.content) {
                    setText(post.content)
                    setSelection(text?.length ?: 0)
                    requestFocus()
                }
                binding.editContent.text = post.content
                binding.editGroup.visibility = View.VISIBLE
                AndroidUtils.showKeyboard(binding.content)
            }
        }
        binding.save.setOnClickListener {
            val text = binding.content.text.toString()
            if (text.isNullOrBlank()) {
                Toast.makeText(
                    this,
                    R.string.error_empty_content,
                    Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            viewModel.save(text.toString())

            binding.editGroup.visibility = View.GONE
            AndroidUtils.hideKeyboard(it)
            binding.content.setText("")
            binding.content.clearFocus()
        }
    }
}