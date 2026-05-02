package com.muhammadsusilo.poltek

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.loopj.android.http.AsyncHttpClient
import com.loopj.android.http.AsyncHttpResponseHandler
import cz.msebera.android.httpclient.Header
import com.muhammadsusilo.poltek.databinding.ActivityListQuotesBinding

// ✅ TAMBAHAN IMPORT (WAJIB UNTUK JSON ARRAY)
import org.json.JSONArray

class ListQuotesActivity : AppCompatActivity() {

    companion object {
        private val TAG = ListQuotesActivity::class.java.simpleName
    }

    private lateinit var binding: ActivityListQuotesBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListQuotesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val layoutManager = LinearLayoutManager(this)
        binding.listQuotes.layoutManager = layoutManager

        val itemDecoration = DividerItemDecoration(this, layoutManager.orientation)
        binding.listQuotes.addItemDecoration(itemDecoration)

        getListQuotes()
    }

    private fun getListQuotes() {
        binding.progressBar.visibility = View.VISIBLE

        val client = AsyncHttpClient()
        val url = "https://quote-api.dicoding.dev/list"

        client.get(url, object : AsyncHttpResponseHandler() {

            override fun onSuccess(
                statusCode: Int,
                headers: Array<Header>,
                responseBody: ByteArray
            ) {

                // 🔽 ==========================
                // 🔥 BAGIAN YANG DIGANTI / DITAMBAHKAN (HALAMAN 18 NO 11)
                // 🔽 ==========================

                binding.progressBar.visibility = View.INVISIBLE

                val listQuote = ArrayList<String>() // list untuk nampung data
                val result = String(responseBody)   // ubah response ke String

                try {
                    val jsonArray = JSONArray(result) // ubah ke JSON Array

                    // 🔁 looping semua data JSON
                    for (i in 0 until jsonArray.length()) {
                        val jsonObject = jsonArray.getJSONObject(i)

                        val quote = jsonObject.getString("en")     // ambil quote
                        val author = jsonObject.getString("author") // ambil author

                        // simpan ke list
                        listQuote.add("\n$quote\n — $author\n")
                    }

                    // 🔥 tampilkan ke RecyclerView
                    val adapter = QuoteAdapter(listQuote)
                    binding.listQuotes.adapter = adapter

                } catch (e: Exception) {
                    Toast.makeText(this@ListQuotesActivity, e.message, Toast.LENGTH_SHORT).show()
                    e.printStackTrace()
                }

                // 🔼 ==========================
                // 🔥 AKHIR BAGIAN YANG DIGANTI
                // 🔼 ==========================
            }

            override fun onFailure(
                statusCode: Int,
                headers: Array<Header>,
                responseBody: ByteArray,
                error: Throwable
            ) {
                binding.progressBar.visibility = View.INVISIBLE

                val errorMessage = when (statusCode) {
                    401 -> "$statusCode : Bad Request"
                    403 -> "$statusCode : Forbidden"
                    404 -> "$statusCode : Not Found"
                    else -> "$statusCode : ${error.message}"
                }

                Toast.makeText(this@ListQuotesActivity, errorMessage, Toast.LENGTH_SHORT).show()
            }
        })
    }
}