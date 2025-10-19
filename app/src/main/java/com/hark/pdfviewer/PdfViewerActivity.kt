package com.hark.pdfviewer

import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresExtension
import androidx.appcompat.app.AppCompatActivity
import androidx.pdf.viewer.fragment.PdfViewerFragment
import com.google.android.material.appbar.MaterialToolbar

class PdfViewerActivity : AppCompatActivity() {

    private lateinit var toolbar: MaterialToolbar
    private lateinit var btnSelectPdf: Button
    private lateinit var pageInfo: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var errorText: TextView

    private var currentUri: Uri? = null

    @RequiresExtension(extension = Build.VERSION_CODES.S, version = 13)
    private val pdfPickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            loadPdfFromUri(it)
        }
    }

    @RequiresExtension(extension = Build.VERSION_CODES.S, version = 13)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pdf_viewer)

        initViews()
        setupListeners()

        // Handle intent if PDF is shared with the app
        intent?.data?.let { uri ->
            loadPdfFromUri(uri)
        }
    }

    private fun initViews() {
        toolbar = findViewById(R.id.toolbar)
        btnSelectPdf = findViewById(R.id.btn_select_pdf)
        pageInfo = findViewById(R.id.page_info)
        progressBar = findViewById(R.id.progress_bar)
        errorText = findViewById(R.id.error_text)

        setSupportActionBar(toolbar)
        supportActionBar?.title = "PDF Viewer"
    }

    @RequiresExtension(extension = Build.VERSION_CODES.S, version = 13)
    private fun setupListeners() {
        btnSelectPdf.setOnClickListener {
            openPdfPicker()
        }
    }

    @RequiresExtension(extension = Build.VERSION_CODES.S, version = 13)
    private fun openPdfPicker() {
        pdfPickerLauncher.launch("application/pdf")
    }

    @RequiresExtension(extension = Build.VERSION_CODES.S, version = 13)
    private fun loadPdfFromUri(uri: Uri) {
        try {
            showLoading(true)
            hideError()

            currentUri = uri

            // Get the PdfViewerFragment from the container
            val pdfFragment = supportFragmentManager.findFragmentById(R.id.pdf_viewer_container) as? PdfViewerFragment

            if (pdfFragment != null) {
                // Set the document URI
                pdfFragment.documentUri = uri

                // Get file name from URI
                val fileName = getFileName(uri)
                supportActionBar?.title = fileName ?: "PDF Viewer"

                showLoading(false)
                pageInfo.text = "PDF Loaded"
            } else {
                throw IllegalStateException("PdfViewerFragment not found")
            }

        } catch (e: Exception) {
            showLoading(false)
            showError("Error loading PDF: ${e.message}")
            Toast.makeText(this, "Failed to load PDF", Toast.LENGTH_SHORT).show()
        }
    }

    private fun getFileName(uri: Uri): String? {
        var fileName: String? = null
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst() && nameIndex != -1) {
                fileName = cursor.getString(nameIndex)
            }
        }
        return fileName
    }

    private fun showLoading(show: Boolean) {
        progressBar.visibility = if (show) View.VISIBLE else View.GONE
    }

    private fun showError(message: String) {
        errorText.text = message
        errorText.visibility = View.VISIBLE
    }

    private fun hideError() {
        errorText.visibility = View.GONE
    }
}
