package com.ifpd.aiguide

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.WindowManager
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var tts: TtsManager
    private lateinit var tvAnswer: TextView
    private lateinit var tvQuestion: TextView
    private lateinit var tvStatus: TextView
    private lateinit var etSearch: EditText
    private lateinit var llCategories: LinearLayout
    private lateinit var llItems: LinearLayout
    private lateinit var scrollItems: ScrollView
    private lateinit var btnBack: Button
    private lateinit var viewSpeaking: View

    private val sleepHandler = Handler(Looper.getMainLooper())
    private val sleepRunnable = Runnable {
        tts.speak(KnowledgeBase.SLEEP_WARN)
    }
    private val SLEEP_DELAY_MS = 5 * 60 * 1000L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )
        setContentView(R.layout.activity_main)

        tvAnswer     = findViewById(R.id.tv_answer)
        tvQuestion   = findViewById(R.id.tv_question)
        tvStatus     = findViewById(R.id.tv_status)
        etSearch     = findViewById(R.id.et_search)
        llCategories = findViewById(R.id.ll_categories)
        llItems      = findViewById(R.id.ll_items)
        scrollItems  = findViewById(R.id.scroll_items)
        btnBack      = findViewById(R.id.btn_back)
        viewSpeaking = findViewById(R.id.view_speaking)

        tts = TtsManager(this)
        tts.onSpeakStart = { runOnUiThread { viewSpeaking.visibility = View.VISIBLE } }
        tts.onSpeakDone  = { runOnUiThread { viewSpeaking.visibility = View.GONE } }

        buildCategoryButtons()

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val q = s.toString().trim()
                if (q.length >= 2) KnowledgeBase.search(q)?.let { showAnswer(it) }
            }
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) {}
            override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c: Int) {}
        })

        btnBack.setOnClickListener { showCategories() }

        Handler(Looper.getMainLooper()).postDelayed({
            tts.speak(KnowledgeBase.GREETING)
        }, 1200)

        resetSleepTimer()
    }

    private fun buildCategoryButtons() {
        llCategories.removeAllViews()
        KnowledgeBase.categories.forEach { category ->
            val btn = Button(this).apply {
                text = category
                textSize = 18f
                setPadding(40, 30, 40, 30)
                setOnClickListener { resetSleepTimer(); showCategoryItems(category) }
            }
            llCategories.addView(btn)
        }
        showCategories()
    }

    private fun showCategories() {
        llCategories.visibility = View.VISIBLE
        scrollItems.visibility  = View.GONE
        btnBack.visibility      = View.GONE
        tvQuestion.text = "궁금한 기능을 선택하거나 검색해 주세요"
        tvAnswer.text   = ""
        tvStatus.text   = "오프라인 작동 중 | 매뉴얼 기반 AI"
    }

    private fun showCategoryItems(category: String) {
        llCategories.visibility = View.GONE
        scrollItems.visibility  = View.VISIBLE
        btnBack.visibility      = View.VISIBLE
        tvQuestion.text = "[$category] 항목을 선택하세요"
        tvAnswer.text   = ""
        llItems.removeAllViews()
        KnowledgeBase.byCategory(category).forEach { item ->
            val btn = Button(this).apply {
                text = item.question
                textSize = 16f
                setPadding(30, 24, 30, 24)
                setOnClickListener { resetSleepTimer(); showAnswer(item) }
            }
            llItems.addView(btn)
        }
    }

    private fun showAnswer(item: KnowledgeBase.QAItem) {
        tvQuestion.text = "Q. ${item.question}"
        tvAnswer.text   = item.answer
        tvStatus.text   = "카테고리: ${item.category}"
        tts.speak(item.voiceAnswer)
        resetSleepTimer()
    }

    private fun resetSleepTimer() {
        sleepHandler.removeCallbacks(sleepRunnable)
        sleepHandler.postDelayed(sleepRunnable, SLEEP_DELAY_MS)
    }

    override fun onUserInteraction() {
        super.onUserInteraction()
        resetSleepTimer()
    }

    override fun onDestroy() {
        sleepHandler.removeCallbacksAndMessages(null)
        tts.destroy()
        super.onDestroy()
    }
}
