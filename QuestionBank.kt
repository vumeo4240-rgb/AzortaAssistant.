package com.azorta.assistant

import android.content.Context
import org.json.JSONArray
import java.text.Normalizer
import kotlin.math.max

class QuestionBank(context: Context) {
    private val entries = mutableListOf<Entry>()

    init {
        try {
            val raw = context.assets.open("question_bank.json").bufferedReader().use { it.readText() }
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                entries += Entry(
                    obj.optString("question"),
                    obj.optString("answer"),
                    obj.optString("explanation")
                )
            }
        } catch (_: Exception) { }
    }

    fun findSimilar(query: String): String {
        if (entries.isEmpty()) return "Ngân hàng hiện chưa có dữ liệu mẫu. Bạn có thể bổ sung câu hỏi ôn tập của mình vào assets/question_bank.json."
        val q = normalize(query)
        val best = entries.map { it to score(q, normalize(it.question)) }
            .maxByOrNull { it.second }
        if (best == null || best.second < 0.25) return "Chưa tìm thấy câu tương tự đủ tin cậy trong ngân hàng. Không nên đoán đáp án; hãy kiểm tra lời giải bằng kiến thức môn học."
        val e = best.first
        return "Câu tương tự trong ngân hàng (độ tương đồng ước tính ${"%.0f".format(best.second * 100)}%):\n\n" +
            "Câu hỏi: ${e.question}\n\nĐáp án đã lưu: ${e.answer}\n\nGiải thích: ${e.explanation}\n\n" +
            "Hãy đối chiếu nội dung và lựa chọn; kết quả tương đồng không đảm bảo đây là cùng một câu."
    }

    private fun normalize(s: String): String {
        val noMarks = Normalizer.normalize(s.lowercase(), Normalizer.Form.NFD)
            .replace("\\p{Mn}+".toRegex(), "")
        return noMarks.replace("[^a-z0-9 ]".toRegex(), " ")
            .split("\\s+".toRegex()).filter { it.length > 1 }.toSet().joinToString(" ")
    }

    private fun score(a: String, b: String): Double {
        val aa = a.split(" ").filter { it.isNotBlank() }.toSet()
        val bb = b.split(" ").filter { it.isNotBlank() }.toSet()
        if (aa.isEmpty() || bb.isEmpty()) return 0.0
        return aa.intersect(bb).size.toDouble() / max(aa.union(bb).size, 1)
    }

    private data class Entry(val question: String, val answer: String, val explanation: String)
}
