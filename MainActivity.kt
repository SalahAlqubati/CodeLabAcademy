package com.codelab.academy

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Typeface
import android.graphics.Color
import android.net.Uri
import android.view.Gravity
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.widget.*
import android.text.method.ScrollingMovementMethod
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private lateinit var editor: EditText
    private lateinit var console: TextView
    private lateinit var runButton: Button
    private val executor = Executors.newSingleThreadExecutor()
    private val bg = Color.rgb(11, 18, 32)
    private val panel = Color.rgb(20, 30, 48)
    private val cyan = Color.rgb(56, 189, 248)
    private val white = Color.rgb(226, 232, 240)
    private val requestOpen = 4101
    private val requestSave = 4102

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(12))
            setBackgroundColor(bg)
        }
        val heading = TextView(this).apply {
            text = "CodeLab Academy\nبيئة Python التعليمية"
            setTextColor(white)
            textSize = 22f
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.START
            setPadding(0, 0, 0, dp(12))
        }
        root.addView(heading)

        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        runButton = actionButton("▶ تشغيل", cyan) { runPython() }
        actions.addView(runButton, weighted())
        actions.addView(actionButton("فتح", panel) { openFile() }, weighted())
        actions.addView(actionButton("حفظ", panel) { saveFile() }, weighted())
        actions.addView(actionButton("مثال", panel) { loadExample() }, weighted())
        root.addView(actions)

        val editorTitle = sectionTitle("محرر Python")
        root.addView(editorTitle)
        editor = EditText(this).apply {
            setText("print('Hello, CodeLab!')\n\nfor i in range(1, 6):\n    print('الرقم:', i)")
            setTextColor(Color.rgb(226, 232, 240))
            setHintTextColor(Color.GRAY)
            setHint("اكتب كود Python هنا...")
            textSize = 15f
            typeface = Typeface.MONOSPACE
            gravity = Gravity.TOP or Gravity.START
            setPadding(dp(12), dp(12), dp(12), dp(12))
            setBackgroundColor(panel)
            minLines = 9
            isVerticalScrollBarEnabled = true
            setHorizontallyScrolling(true)
        }
        root.addView(editor, LinearLayout.LayoutParams(-1, 0, 1.25f))

        val consoleHeader = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        consoleHeader.addView(sectionTitle("النتائج / Console"), LinearLayout.LayoutParams(0, -2, 1f))
        val clear = actionButton("مسح", panel) { console.text = "بانتظار تنفيذ الكود..." }
        consoleHeader.addView(clear)
        root.addView(consoleHeader)
        console = TextView(this).apply {
            text = "بانتظار تنفيذ الكود..."
            setTextColor(Color.rgb(134, 239, 172))
            textSize = 13f
            typeface = Typeface.MONOSPACE
            setPadding(dp(12), dp(10), dp(12), dp(10))
            setBackgroundColor(Color.rgb(5, 10, 20))
            gravity = Gravity.TOP or Gravity.START
            minLines = 5
            maxLines = 9
            isVerticalScrollBarEnabled = true
            movementMethod = ScrollingMovementMethod.getInstance()
        }
        root.addView(console, LinearLayout.LayoutParams(-1, 0, 0.8f))
        val footer = TextView(this).apply {
            text = "Python 3.13 • تشغيل محلي على الجهاز"
            setTextColor(Color.GRAY)
            textSize = 11f
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, 0)
        }
        root.addView(footer)
        setContentView(root)
    }

    private fun sectionTitle(value: String) = TextView(this).apply {
        text = value
        setTextColor(cyan)
        textSize = 14f
        setTypeface(null, Typeface.BOLD)
        setPadding(0, dp(12), 0, dp(7))
    }

    private fun actionButton(label: String, color: Int, click: () -> Unit) = Button(this).apply {
        text = label
        textSize = 12f
        isAllCaps = false
        setTextColor(if (color == cyan) Color.rgb(3, 20, 35) else white)
        setBackgroundColor(color)
        setOnClickListener { click() }
        minimumWidth = 0
        setPadding(dp(3), 0, dp(3), 0)
    }

    private fun weighted() = LinearLayout.LayoutParams(0, dp(46), 1f).apply {
        marginEnd = dp(5)
    }

    private fun runPython() {
        val source = editor.text.toString()
        if (source.isBlank()) {
            console.text = "اكتب كود Python أولاً."
            return
        }
        runButton.isEnabled = false
        runButton.text = "جارٍ التشغيل..."
        console.setTextColor(Color.rgb(250, 204, 21))
        console.text = "يتم تهيئة Python وتنفيذ الكود..."
        (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
            .hideSoftInputFromWindow(editor.windowToken, 0)

        executor.execute {
            val result = try {
                if (!Python.isStarted()) Python.start(AndroidPlatform(this))
                Python.getInstance().getModule("runner").callAttr("run_code", source).toString()
            } catch (e: Exception) {
                "تعذر تشغيل Python:\n${e.javaClass.simpleName}: ${e.message ?: "خطأ غير معروف"}"
            }
            runOnUiThread {
                console.text = result
                console.setTextColor(if (result.contains("Traceback") || result.startsWith("تعذر")) Color.rgb(252, 165, 165) else Color.rgb(134, 239, 172))
                runButton.isEnabled = true
                runButton.text = "▶ تشغيل"
            }
        }
    }

    private fun loadExample() {
        editor.setText("""# مثال: أساسيات Python
names = ["أحمد", "سارة", "محمد"]
for number, name in enumerate(names, start=1):
    print(number, name)

print("عدد الأسماء:", len(names))
""".trimIndent())
        console.text = "تم تحميل المثال. اضغط تشغيل."
    }

    private fun openFile() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "text/*"
        }
        startActivityForResult(intent, requestOpen)
    }

    private fun saveFile() {
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "text/x-python"
            putExtra(Intent.EXTRA_TITLE, "main.py")
        }
        startActivityForResult(intent, requestSave)
    }

    @Deprecated("Using the platform document picker for broad Android compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != Activity.RESULT_OK) return
        val uri: Uri = data?.data ?: return
        try {
            when (requestCode) {
                requestOpen -> {
                    contentResolver.openInputStream(uri)?.bufferedReader()?.use {
                        editor.setText(it.readText())
                    }
                    console.text = "تم فتح الملف بنجاح."
                }
                requestSave -> {
                    contentResolver.openOutputStream(uri, "wt")?.bufferedWriter()?.use {
                        it.write(editor.text.toString())
                    }
                    console.text = "تم حفظ الملف بنجاح."
                }
            }
        } catch (e: Exception) {
            console.text = "خطأ في التعامل مع الملف: ${e.message}"
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        executor.shutdown()
        super.onDestroy()
    }
}
