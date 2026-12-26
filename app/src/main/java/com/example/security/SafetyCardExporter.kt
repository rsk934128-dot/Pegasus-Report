package com.example.security

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.DeviceAuditSummary
import com.example.ui.components.toBengaliDigits
import java.io.File
import java.io.FileOutputStream

/**
 * Generates an editorial Obsidian-styled Bengali PNG safety summary card using
 * Android Canvas and bundled Bengali fonts, then shares it via FileProvider.
 */
object SafetyCardExporter {

    private const val WIDTH = 1080
    private const val HEIGHT = 1350

    fun renderSafetyCardBitmap(
        context: Context,
        auditSummary: DeviceAuditSummary? = null,
        completedChecklistCount: Int = 0,
        totalChecklistCount: Int = 6,
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val headingTypeface = runCatching {
            ResourcesCompat.getFont(context, R.font.hind_siliguri)
        }.getOrNull()
        val bodyTypeface = runCatching {
            ResourcesCompat.getFont(context, R.font.noto_sans_bengali)
        }.getOrNull()

        // Background gradient
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(),
                intArrayOf(Color.parseColor("#0B0F17"), Color.parseColor("#111B2B"), Color.parseColor("#091019")),
                null,
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(), bgPaint)

        // Subtle decorative top crimson glow bar
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                64f, 0f, WIDTH - 64f, 0f,
                intArrayOf(Color.parseColor("#E5384B"), Color.parseColor("#F5A623"), Color.parseColor("#2DD4BF")),
                null,
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRoundRect(RectF(64f, 64f, WIDTH - 64f, 76f), 6f, 6f, accentPaint)

        // Outer dossier frame
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = Color.parseColor("#28354B")
        }
        canvas.drawRoundRect(RectF(44f, 44f, WIDTH - 44f, HEIGHT - 44f), 36f, 36f, framePaint)

        // Badge pill
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#3A1219") }
        canvas.drawRoundRect(RectF(72f, 118f, 450f, 174f), 28f, 28f, badgePaint)
        val badgeTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFB3BC")
            textSize = 26f
            typeface = headingTypeface
            isFakeBoldText = true
        }
        canvas.drawText("ডিজিটাল সুরক্ষা কার্ড", 108f, 155f, badgeTextPaint)

        // Main title
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F3F6FA")
            textSize = 68f
            typeface = headingTypeface
            isFakeBoldText = true
        }
        canvas.drawText("পেগাসাস স্পাইওয়্যার", 72f, 272f, titlePaint)

        val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#9BA7B8")
            textSize = 32f
            typeface = bodyTypeface
        }
        canvas.drawText("স্মার্টফোন সুরক্ষার জরুরি ৫টি নিয়ম", 72f, 326f, subPaint)

        // Key metrics row
        val metricBoxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#141E2F") }
        val metrics = listOf(
            Triple("১,৪০০+", "আক্রান্ত ডিভাইস", "#E5384B"),
            Triple("০ ক্লিক", "জিরো-ক্লিক ঝুঁকি", "#F5A623"),
            Triple(
                if (auditSummary != null) "${auditSummary.scorePercent.toBengaliDigits()}%" else "সতর্কতা",
                if (auditSummary != null) "নিরাপত্তা স্কোর" else "চেকলিস্ট ${completedChecklistCount.toBengaliDigits()}/${totalChecklistCount.toBengaliDigits()}",
                "#2DD4BF",
            ),
        )
        val cardWidth = (WIDTH - 144f - 36f) / 3f
        metrics.forEachIndexed { i, (big, small, hex) ->
            val left = 72f + i * (cardWidth + 18f)
            val rect = RectF(left, 376f, left + cardWidth, 514f)
            canvas.drawRoundRect(rect, 24f, 24f, metricBoxPaint)
            canvas.drawRoundRect(rect, 24f, 24f, framePaint)

            val bigPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor(hex)
                textSize = 46f
                typeface = headingTypeface
                isFakeBoldText = true
            }
            val smallPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#CBD5E1")
                textSize = 24f
                typeface = bodyTypeface
            }
            canvas.drawText(big, left + 22f, 444f, bigPaint)
            canvas.drawText(small, left + 22f, 488f, smallPaint)
        }

        // 5 Safety Tips list
        val tips = listOf(
            "১. সপ্তাহে অন্তত ২–৩ বার ফোন সম্পূর্ণ বন্ধ করে পুনরায় চালু করুন।",
            "২. অ্যান্ড্রয়েড ও সব মেসেজিং অ্যাপের নিরাপত্তা আপডেট ইনস্টল রাখুন।",
            "৩. অজানা এসএমএস বা লিংকে কখনো ক্লিক বা OTP শেয়ার করবেন না।",
            "৪. অব্যবহৃত অ্যাপের ক্যামেরা, মাইক ও লোকেশন পারমিশন বন্ধ করুন।",
            "৫. সাধারণ ব্যবহারে USB Debugging (ADB) নিষ্ক্রিয় রাখুন।",
        )

        val listBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#111824") }
        val listRect = RectF(72f, 558f, WIDTH - 72f, 1188f)
        canvas.drawRoundRect(listRect, 28f, 28f, listBgPaint)
        canvas.drawRoundRect(listRect, 28f, 28f, framePaint)

        val tipTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F3F6FA")
            textSize = 31f
            typeface = bodyTypeface
        }

        var yPos = 612f
        tips.forEach { tip ->
            val layout = StaticLayout.Builder
                .obtain(tip, 0, tip.length, tipTextPaint, WIDTH - 220)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(6f, 1.15f)
                .build()
            canvas.save()
            canvas.translate(110f, yPos)
            layout.draw(canvas)
            canvas.restore()
            yPos += layout.height + 28f
        }

        // Footer
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#2DD4BF")
            textSize = 26f
            typeface = headingTypeface
            isFakeBoldText = true
        }
        canvas.drawText("পেগাসাস রিপোর্ট • সচেতন থাকুন, নিরাপদ থাকুন", 72f, 1258f, footerPaint)

        return bitmap
    }

    fun exportAndSharePng(
        context: Context,
        auditSummary: DeviceAuditSummary?,
        completedChecklistCount: Int,
        totalChecklistCount: Int,
    ): Boolean {
        return runCatching {
            val bitmap = renderSafetyCardBitmap(
                context = context,
                auditSummary = auditSummary,
                completedChecklistCount = completedChecklistCount,
                totalChecklistCount = totalChecklistCount,
            )
            val cacheFolder = File(context.cacheDir, "shared_cards").apply { mkdirs() }
            val imageFile = File(cacheFolder, "pegasus_safety_card.png")
            FileOutputStream(imageFile).use { stream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            }
            bitmap.recycle()

            val authority = "${context.packageName}.fileprovider"
            val contentUri = FileProvider.getUriForFile(context, authority, imageFile)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, contentUri)
                putExtra(
                    Intent.EXTRA_SUBJECT,
                    context.getString(R.string.share_report_subject),
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(
                Intent.createChooser(shareIntent, context.getString(R.string.action_share))
            )
            true
        }.getOrDefault(false)
    }
}
