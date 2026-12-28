package com.azorta.assistant

import androidx.activity.ComponentActivity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

class MainActivity : ComponentActivity() {
    private lateinit var status: TextView
    private lateinit var extracted: EditText
    private lateinit var result: TextView
    private lateinit var bank: QuestionBank
    private val pickImage = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri: Uri? -> if (uri != null) readImage(uri) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bank = QuestionBank(this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 36, 28, 28)
            setBackgroundColor(Color.rgb(18, 20, 29))
        }
        val title = TextView(this).apply {
            text = "Azorta Assistant 1.2"
            textSize = 25f
            setTextColor(Color.WHITE)
        }
        status = TextView(this).apply {
            text = "Trợ lý học tập: chọn ảnh câu hỏi hoặc nhập nội dung để nhận diện và ôn tập."
            textSize = 14f
            setTextColor(Color.LTGRAY)
            setPadding(0, 14, 0, 14)
        }
        val overlayOn = Button(this).apply {
            text = "Bật nút nổi"
            setOnClickListener {
                if (Settings.canDrawOverlays(this@MainActivity)) {
                    startService(Intent(this@MainActivity, OverlayService::class.java))
                    status.text = "Đã bật nút nổi."
                } else {
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")))
                }
            }
        }
        val overlayOff = Button(this).apply {
            text = "Tắt nút nổi"
            setOnClickListener {
                stopService(Intent(this@MainActivity, OverlayService::class.java))
                status.text = "Đã tắt nút nổi."
            }
        }
        val choose = Button(this).apply {
            text = "Chọn ảnh câu hỏi để OCR"
            setOnClickListener { pickImage.launch("image/*") }
        }
        extracted = EditText(this).apply {
            hint = "Văn bản câu hỏi (có thể chỉnh sửa tại đây)"
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            setBackgroundColor(Color.rgb(38, 42, 55))
            minLines = 4
            gravity = android.view.Gravity.TOP
            setPadding(12, 12, 12, 12)
        }
        val search = Button(this).apply {
            text = "Tra cứu ngân hàng câu hỏi"
            setOnClickListener {
                val q = extracted.text.toString()
                result.text = if (q.isBlank()) "Hãy nhập hoặc nhận diện câu hỏi trước."
                    else bank.findSimilar(q)
            }
        }
        val explain = Button(this).apply {
            text = "Mở hướng dẫn kết nối AI"
            setOnClickListener {
                result.text = "AI chưa được kết nối. Cần một backend riêng để giữ API key an toàn. " +
                    "Không dán API key bí mật trực tiếp vào APK. Khi có backend, cấu hình endpoint HTTPS " +
                    "và chỉ gửi câu hỏi ôn tập do bạn chủ động cung cấp."
            }
        }
        result = TextView(this).apply {
            text = "Kết quả tra cứu sẽ hiển thị ở đây."
            textSize = 15f
            setTextColor(Color.WHITE)
            setPadding(0, 18, 0, 18)
        }
        root.addView(title)
        root.addView(status)
        root.addView(overlayOn)
        root.addView(overlayOff)
        root.addView(choose)
        root.addView(extracted, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = 12 })
        root.addView(search)
        root.addView(explain)
        root.addView(result)
        val scroll = ScrollView(this)
        scroll.addView(root)
        setContentView(scroll)
    }

    private fun readImage(uri: Uri) {
        status.text = "Đang nhận diện chữ trong ảnh..."
        try {
            val image = InputImage.fromFilePath(this, uri)
            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            recognizer.process(image)
                .addOnSuccessListener { visionText ->
                    extracted.setText(visionText.text)
                    status.text = if (visionText.text.isBlank())
                        "Không tìm thấy chữ. Hãy chọn ảnh rõ hơn."
                    else "Đã nhận diện xong. Kiểm tra lại văn bản trước khi tra cứu."
                    recognizer.close()
                }
                .addOnFailureListener { e ->
                    status.text = "OCR lỗi: ${e.localizedMessage ?: "không xác định"}"
                    recognizer.close()
                }
        } catch (e: Exception) {
            status.text = "Không mở được ảnh: ${e.localizedMessage ?: "lỗi"}"
        }
    }
}
