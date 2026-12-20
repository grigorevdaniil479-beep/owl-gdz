package com.example.owl

import android.Manifest
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.provider.MediaStore
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

class MainActivity : AppCompatActivity() {
    private lateinit var input: EditText
    private lateinit var output: TextView
    private val GEMINI_KEY = "ТВОЙ_КЛЮЧ"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 64, 32, 32)
        }
        input = EditText(this).apply { hint = "Напиши задание..." }
        val btnAsk = Button(this).apply { text = "Спросить сову" }
        val btnPhoto = Button(this).apply { text = "📷 Сфоткать" }
        output = TextView(this).apply { textSize = 16f; setPadding(0, 32, 0, 0) }

        root.addView(input)
        root.addView(btnAsk)
        root.addView(btnPhoto)
        root.addView(output)
        setContentView(root)

        btnAsk.setOnClickListener { askGemini(input.text.toString()) }
        btnPhoto.setOnClickListener { openCamera() }

        requestPermissions(arrayOf(Manifest.permission.CAMERA), 1)
    }

    private fun openCamera() {
        val i = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        startActivityForResult(i, 100)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == RESULT_OK) {
            val bmp = data?.extras?.get("data") as Bitmap
            output.text = "Распознаю..."
            val image = InputImage.fromBitmap(bmp, 0)
            TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
                .process(image)
                .addOnSuccessListener { result ->
                    input.setText(result.text)
                    askGemini(result.text)
                }
                .addOnFailureListener { output.text = "Не распознал: ${it.message}" }
        }
    }

    private fun askGemini(question: String) {
        if (question.isBlank()) return
        output.text = "Сова думает..."
        GeminiClient.ask(GEMINI_KEY, question) { answer ->
            runOnUiThread { output.text = answer }
        }
    }
}
