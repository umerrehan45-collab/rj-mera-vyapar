package com.example.ui

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.data.BusinessSettings
import com.example.data.TransactionType
import com.example.data.VyaparFormatters
import com.example.data.VyaparTransaction
import java.io.File
import java.io.FileOutputStream

@Composable
fun InvoicePrintPreviewDialog(
    tx: VyaparTransaction,
    settings: BusinessSettings,
    onDismiss: () -> Unit,
    onConvertToBill: ((VyaparTransaction) -> Unit)? = null
) {
    val context = LocalContext.current
    val extra = remember(settings) { settings.extraConfig() }
    var previewStyle by remember(extra.printStyle) { mutableStateOf(extra.printStyle) }

    val sym = settings.currencySymbol
    val dec = if (extra.printShowDecimal) settings.decimalPlaces else 0
    val grouping = extra.printAmountGrouping
    val txType = tx.resolvedType()
    val txTitle = VyaparFormatters.printTransactionTitle(txType, extra)
    val showAmounts = txType != TransactionType.DELIVERY_CHALLAN || extra.printAmountOnChallan || tx.printAmountOnChallan
    val convertible = txType == TransactionType.ESTIMATE ||
        txType == TransactionType.SALE_ORDER ||
        txType == TransactionType.DELIVERY_CHALLAN ||
        txType == TransactionType.PURCHASE_ORDER
    val printAccent = when (extra.printThemeColor) {
        "VYAPAR_RED" -> Color(0xFFD32F2F)
        "ROYAL_BLUE" -> Color(0xFF1565C0)
        "EMERALD" -> Color(0xFF0F6B4E)
        "SLATE" -> Color(0xFF334155)
        else -> Color(0xFF0E7490) // CLASSIC_TEAL
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$txTitle #${tx.invoiceNumber}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${tx.partyName} • ${VyaparFormatters.formatReadableDate(tx.dateKey, settings.dateFormat)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = previewStyle == "REGULAR",
                        onClick = { previewStyle = "REGULAR" },
                        label = { Text("Regular (${extra.printPageSize})") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                    FilterChip(
                        selected = previewStyle == "THERMAL",
                        onClick = { previewStyle = "THERMAL" },
                        label = { Text("Thermal Receipt") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }

                // Printable Bill Sheet Preview
                Surface(
                    color = Color.White,
                    contentColor = Color(0xFF1A1A1A),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Color(0xFFD0D0D0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val isThermal = previewStyle == "THERMAL"
                    val monoFamily = if (isThermal) FontFamily.Monospace else FontFamily.Default
                    val baseSize = when (extra.printTextSize) {
                        "SMALL" -> 11.sp
                        "LARGE" -> 14.sp
                        else -> 12.sp
                    }
                    val companyTitleSize = when (extra.printCompanyNameSize) {
                        "SMALL" -> 13.sp
                        "MEDIUM" -> 15.sp
                        else -> if (isThermal) 16.sp else 18.sp
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(if (isThermal) 12.dp else 14.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        if (extra.printExtraTopSpaces > 0) {
                            Spacer(modifier = Modifier.height((extra.printExtraTopSpaces * 4).dp))
                        }
                        if (extra.printOriginalDuplicate) {
                            Text(
                                text = "ORIGINAL FOR RECIPIENT",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = printAccent,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (extra.printShowLogo || extra.printCompanyName) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = if (isThermal) Arrangement.Center else Arrangement.Start,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (extra.printShowLogo) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(printAccent)
                                    ) {
                                        Text(
                                            text = settings.businessName.take(2).uppercase().ifBlank { "RJ" },
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                    if (extra.printCompanyName) {
                                        Spacer(Modifier.width(8.dp))
                                    }
                                }
                                if (extra.printCompanyName) {
                                    Text(
                                        text = settings.businessName.uppercase(),
                                        fontSize = companyTitleSize,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = monoFamily,
                                        color = printAccent
                                    )
                                }
                            }
                        }
                        if (extra.printShowAddress && settings.address.isNotBlank()) {
                            Text(
                                text = settings.address,
                                fontSize = baseSize,
                                fontFamily = monoFamily,
                                textAlign = if (isThermal) TextAlign.Center else TextAlign.Start,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        val contactParts = listOfNotNull(
                            if (extra.printShowPhone && settings.phone.isNotBlank()) "Ph: ${settings.phone}" else null,
                            if (extra.printShowEmail && settings.email.isNotBlank()) settings.email else null
                        )
                        if (contactParts.isNotEmpty()) {
                            Text(
                                text = contactParts.joinToString(" | "),
                                fontSize = baseSize,
                                fontFamily = monoFamily
                            )
                        }
                        if ((extra.printTinOnSale && settings.gstin.isNotBlank()) || extra.ntnNumber.isNotBlank()) {
                            val taxIds = listOfNotNull(
                                if (extra.printTinOnSale) settings.gstin.takeIf { it.isNotBlank() }?.let { "TIN/GST: $it" } else null,
                                extra.ntnNumber.takeIf { it.isNotBlank() }?.let { "NTN: $it" }
                            ).joinToString("  •  ")
                            if (taxIds.isNotBlank()) {
                                Text(taxIds, fontSize = baseSize, fontFamily = monoFamily)
                            }
                        }

                        HorizontalDivider(color = printAccent.copy(alpha = 0.4f))

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(txTitle, fontWeight = FontWeight.Bold, fontSize = baseSize, fontFamily = monoFamily, color = printAccent)
                            Text("#${tx.invoiceNumber}", fontWeight = FontWeight.Bold, fontSize = baseSize, fontFamily = monoFamily)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Bill To: ${tx.partyName}", fontSize = baseSize, fontFamily = monoFamily)
                            Text(
                                VyaparFormatters.formatReadableDate(tx.dateKey, settings.dateFormat) +
                                    if (extra.addTimeOnTxn && tx.txTime.isNotBlank()) " ${tx.txTime}" else "",
                                fontSize = baseSize,
                                fontFamily = monoFamily
                            )
                        }
                        if (tx.dueDate.isNotBlank()) {
                            Text("Due: ${VyaparFormatters.formatReadableDate(tx.dueDate, settings.dateFormat)} ${tx.paymentTerms}", fontSize = baseSize, fontFamily = monoFamily)
                        }
                        if (tx.poNumber.isNotBlank()) {
                            Text("PO #: ${tx.poNumber}", fontSize = baseSize, fontFamily = monoFamily)
                        }
                        if (tx.transportDetails.isNotBlank()) {
                            Text("Transport: ${tx.transportDetails}", fontSize = baseSize, fontFamily = monoFamily)
                        }

                        if (tx.lineItems.isNotEmpty() || extra.printMinTableRows > 0) {
                            HorizontalDivider(color = Color(0xFFCCCCCC))
                            tx.lineItems.forEachIndexed { idx, item ->
                                val freeStr = if (item.freeQty > 0) " +${VyaparFormatters.formatQty(item.freeQty, extra.qtyDecimalPlaces)} free" else ""
                                val qtyText = if (extra.printColQty) " (${VyaparFormatters.formatQty(item.qty, extra.qtyDecimalPlaces)}$freeStr ${item.unit})" else ""
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(
                                        text = "${idx + 1}. ${item.itemName}$qtyText",
                                        fontSize = baseSize,
                                        fontFamily = monoFamily,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (showAmounts) {
                                        Text(
                                            text = VyaparFormatters.formatAmount(item.lineTotal, sym, dec, grouping),
                                            fontSize = baseSize,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFamily = monoFamily
                                        )
                                    }
                                }
                            }
                            val blankRows = (extra.printMinTableRows - tx.lineItems.size).coerceAtLeast(0).coerceAtMost(8)
                            repeat(blankRows) {
                                Text(" ", fontSize = baseSize)
                            }
                            if (extra.printTotalItemQty && tx.lineItems.isNotEmpty()) {
                                val totalQty = tx.lineItems.sumOf { it.qty + it.freeQty }
                                PrintRow("Total Item Qty", VyaparFormatters.formatQty(totalQty, extra.qtyDecimalPlaces), baseSize, monoFamily)
                            }
                        }

                        if (showAmounts) {
                            HorizontalDivider(color = Color(0xFFCCCCCC))
                            if (extra.printShowTaxDetails && tx.taxAmount > 0.01) {
                                PrintRow("Tax / GST", VyaparFormatters.formatAmount(tx.taxAmount, sym, dec, grouping), baseSize, monoFamily)
                            }
                            if (tx.additionalCharges > 0.01) {
                                PrintRow("Additional Charges", VyaparFormatters.formatAmount(tx.additionalCharges, sym, dec, grouping), baseSize, monoFamily)
                            }
                            if (extra.printShowYouSaved && tx.discountAmount > 0.01) {
                                PrintRow("You Saved (Discount)", VyaparFormatters.formatAmount(tx.discountAmount, sym, dec, grouping), baseSize, monoFamily)
                            }
                            PrintRow("GRAND TOTAL", VyaparFormatters.formatAmount(tx.totalAmount, sym, dec, grouping), baseSize, monoFamily, bold = true)
                            if (extra.printShowAmountWords && extra.printWordsFormat != "OFF") {
                                Text("Amount in words: ${VyaparFormatters.amountInWords(tx.totalAmount, extra.printWordsFormat)}", fontSize = 10.sp, fontFamily = monoFamily)
                            }
                            if (txType.isItemDocument() && txType != TransactionType.ESTIMATE) {
                                if (extra.printShowReceived) {
                                    PrintRow("Received / Paid", VyaparFormatters.formatAmount(tx.paidAmount, sym, dec, grouping), baseSize, monoFamily)
                                }
                                if (extra.printShowBalance) {
                                    PrintRow("Balance", VyaparFormatters.formatAmount(tx.balanceAmount, sym, dec, grouping), baseSize, monoFamily)
                                }
                            }
                            if (extra.printPartyCurrentBalance && tx.balanceAmount > 0.01) {
                                PrintRow("Party Current Balance", VyaparFormatters.formatAmount(tx.balanceAmount, sym, dec, grouping), baseSize, monoFamily)
                            }
                            if (extra.printShowPaymentMode) {
                                PrintRow("Payment Mode", "${tx.resolvedPaymentMode().label} (${tx.resolvedPaymentAccount().label})", baseSize, monoFamily)
                            }
                        }

                        if (tx.notes.isNotBlank()) {
                            Text("Note: ${tx.notes}", fontSize = baseSize, fontFamily = monoFamily)
                        }
                        if (extra.printShowDescription && extra.printDescription.isNotBlank()) {
                            Text(extra.printDescription, fontSize = 10.sp, fontFamily = monoFamily)
                        }
                        if (extra.printTerms.isNotBlank()) {
                            Text("Terms: ${extra.printTerms}", fontSize = 10.sp, fontFamily = monoFamily)
                        }
                        if (extra.thankYouMessage.isNotBlank()) {
                            Text(
                                text = extra.thankYouMessage,
                                fontSize = baseSize,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = monoFamily,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (extra.printShowSignature) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = extra.printSignatureText,
                                fontSize = baseSize,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = monoFamily,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (extra.printAcknowledgement) {
                            HorizontalDivider(color = Color(0xFFCCCCCC))
                            Text(
                                text = "Receiver's Acknowledgement: _____________________",
                                fontSize = 10.sp,
                                fontFamily = monoFamily,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }

                // Action Row: Print, Share PDF, WhatsApp
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Button(
                        onClick = {
                            printInvoiceHtml(context, tx, settings, previewStyle == "THERMAL")
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Print")
                    }
                    OutlinedButton(
                        onClick = {
                            exportInvoicePdf(context, tx, settings, previewStyle == "THERMAL")
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("PDF")
                    }
                    OutlinedButton(
                        onClick = {
                            shareOnWhatsApp(
                                context,
                                "${txType.label} ${tx.invoiceNumber}",
                                VyaparFormatters.buildInvoiceShareText(tx, settings)
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("WhatsApp")
                    }
                }

                if (convertible && onConvertToBill != null) {
                    val targetName = if (txType == TransactionType.PURCHASE_ORDER) "Purchase Bill" else "Sale Invoice"
                    OutlinedButton(
                        onClick = {
                            onConvertToBill(tx)
                            onDismiss()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Convert to $targetName")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun PrintRow(
    label: String,
    value: String,
    fontSize: androidx.compose.ui.unit.TextUnit,
    family: FontFamily,
    bold: Boolean = false
) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = fontSize, fontFamily = family, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)
        Text(value, fontSize = fontSize, fontFamily = family, fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium)
    }
}

fun exportInvoicePdf(
    context: Context,
    tx: VyaparTransaction,
    settings: BusinessSettings,
    thermal: Boolean = false
) {
    val extra = settings.extraConfig()
    val sym = settings.currencySymbol
    val dec = if (extra.printShowDecimal) settings.decimalPlaces else 0
    val grouping = extra.printAmountGrouping
    val showAmounts = tx.resolvedType() != TransactionType.DELIVERY_CHALLAN || extra.printAmountOnChallan || tx.printAmountOnChallan
    val txTitle = VyaparFormatters.printTransactionTitle(tx.resolvedType(), extra)

    val pageWidth = if (thermal) 320 else 595
    val pageHeight = if (thermal) 640 else 842
    val pdf = PdfDocument()
    val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
    val page = pdf.startPage(pageInfo)
    val canvas: Canvas = page.canvas

    val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.BLACK
        textSize = when (extra.printCompanyNameSize) {
            "SMALL" -> if (thermal) 12f else 15f
            "MEDIUM" -> if (thermal) 13f else 16f
            else -> if (thermal) 15f else 18f
        }
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.BLACK
        textSize = if (thermal) 10f else 12f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.DKGRAY
        textSize = when (extra.printTextSize) {
            "SMALL" -> 9f
            "LARGE" -> if (thermal) 10.5f else 12f
            else -> if (thermal) 9.5f else 11f
        }
    }
    val linePaint = Paint().apply {
        color = android.graphics.Color.LTGRAY
        strokeWidth = 1f
    }

    val left = 24f
    val right = (pageWidth - 24).toFloat()
    var y = 36f + (extra.printExtraTopSpaces * 10f)

    if (extra.printOriginalDuplicate) {
        canvas.drawText("ORIGINAL FOR RECIPIENT", right - 120f, y, bodyPaint)
        y += 14f
    }
    if (extra.printCompanyName) {
        canvas.drawText(settings.businessName.uppercase(), left, y, titlePaint)
        y += 16f
    }
    if (extra.printShowAddress && settings.address.isNotBlank()) {
        canvas.drawText(settings.address, left, y, bodyPaint)
        y += 14f
    }
    val contactLine = listOfNotNull(
        if (extra.printShowPhone && settings.phone.isNotBlank()) "Ph: ${settings.phone}" else null,
        if (extra.printShowEmail && settings.email.isNotBlank()) settings.email else null
    ).joinToString(" | ")
    if (contactLine.isNotBlank()) {
        canvas.drawText(contactLine, left, y, bodyPaint)
        y += 14f
    }
    val taxLine = listOfNotNull(
        if (extra.printTinOnSale) settings.gstin.takeIf { it.isNotBlank() }?.let { "GST/TIN: $it" } else null,
        extra.ntnNumber.takeIf { it.isNotBlank() }?.let { "NTN: $it" }
    ).joinToString("  |  ")
    if (taxLine.isNotBlank()) {
        canvas.drawText(taxLine, left, y, bodyPaint)
        y += 14f
    }

    canvas.drawLine(left, y, right, y, linePaint)
    y += 16f

    canvas.drawText("$txTitle #${tx.invoiceNumber}", left, y, boldPaint)
    y += 14f
    canvas.drawText("Date: ${VyaparFormatters.formatReadableDate(tx.dateKey, settings.dateFormat)}   Party: ${tx.partyName}", left, y, bodyPaint)
    y += 16f

    if (tx.lineItems.isNotEmpty()) {
        canvas.drawLine(left, y, right, y, linePaint)
        y += 14f
        canvas.drawText("Item", left, y, boldPaint)
        if (extra.printColQty) canvas.drawText("Qty", right - 120f, y, boldPaint)
        if (showAmounts) canvas.drawText("Amount", right - 55f, y, boldPaint)
        y += 12f
        tx.lineItems.forEach { item ->
            if (y > pageHeight - 100) return@forEach
            canvas.drawText(item.itemName.take(28), left, y, bodyPaint)
            if (extra.printColQty) {
                canvas.drawText("${VyaparFormatters.formatQty(item.qty, extra.qtyDecimalPlaces)} ${item.unit}", right - 120f, y, bodyPaint)
            }
            if (showAmounts) {
                canvas.drawText(VyaparFormatters.formatAmount(item.lineTotal, sym, dec, grouping), right - 55f, y, bodyPaint)
            }
            y += 14f
        }
        val extraBlankRows = (extra.printMinTableRows - tx.lineItems.size).coerceAtLeast(0).coerceAtMost(8)
        y += extraBlankRows * 12f
        if (extra.printTotalItemQty) {
            val totalQty = tx.lineItems.sumOf { it.qty + it.freeQty }
            canvas.drawText("Total Qty: ${VyaparFormatters.formatQty(totalQty, extra.qtyDecimalPlaces)}", left, y, bodyPaint)
            y += 14f
        }
    }

    if (showAmounts) {
        y += 4f
        canvas.drawLine(left, y, right, y, linePaint)
        y += 16f
        if (extra.printShowTaxDetails && tx.taxAmount > 0.01) {
            canvas.drawText("Tax / GST: ${VyaparFormatters.formatAmount(tx.taxAmount, sym, dec, grouping)}", left, y, bodyPaint)
            y += 14f
        }
        if (extra.printShowYouSaved && tx.discountAmount > 0.01) {
            canvas.drawText("Discount: ${VyaparFormatters.formatAmount(tx.discountAmount, sym, dec, grouping)}", left, y, bodyPaint)
            y += 14f
        }
        canvas.drawText("GRAND TOTAL: ${VyaparFormatters.formatAmount(tx.totalAmount, sym, dec, grouping)}", left, y, titlePaint)
        y += 16f
        if (extra.printShowAmountWords && extra.printWordsFormat != "OFF") {
            canvas.drawText("In Words: ${VyaparFormatters.amountInWords(tx.totalAmount, extra.printWordsFormat)}", left, y, bodyPaint)
            y += 14f
        }
        if (extra.printShowPaymentMode) {
            canvas.drawText("Mode: ${tx.resolvedPaymentMode().label} (${tx.resolvedPaymentAccount().label})", left, y, bodyPaint)
            y += 16f
        }
    }

    if (extra.printShowDescription && extra.printDescription.isNotBlank()) {
        canvas.drawText(extra.printDescription.take(70), left, y, bodyPaint)
        y += 14f
    }
    if (extra.thankYouMessage.isNotBlank()) {
        canvas.drawText(extra.thankYouMessage, left, y, boldPaint)
        y += 16f
    }
    if (extra.printShowSignature) {
        canvas.drawText(extra.printSignatureText, right - 110f, y + 12f, boldPaint)
        y += 20f
    }
    if (extra.printAcknowledgement) {
        canvas.drawText("Receiver's Acknowledgement: ____________________", left, y + 10f, bodyPaint)
    }

    pdf.finishPage(page)

    val outDir = File(context.cacheDir, "invoices").apply { mkdirs() }
    val safeInv = tx.invoiceNumber.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "bill" }
    val pdfFile = File(outDir, "${safeInv}_${System.currentTimeMillis()}.pdf")
    FileOutputStream(pdfFile).use { fos ->
        pdf.writeTo(fos)
    }
    pdf.close()

    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", pdfFile)
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, "${tx.resolvedType().label} #${tx.invoiceNumber}")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(shareIntent, "Share Invoice PDF"))
}

fun printInvoiceHtml(
    context: Context,
    tx: VyaparTransaction,
    settings: BusinessSettings,
    thermal: Boolean
) {
    val extra = settings.extraConfig()
    val sym = settings.currencySymbol
    val dec = if (extra.printShowDecimal) settings.decimalPlaces else 0
    val grouping = extra.printAmountGrouping
    val showAmounts = tx.resolvedType() != TransactionType.DELIVERY_CHALLAN || extra.printAmountOnChallan || tx.printAmountOnChallan
    val txTitle = VyaparFormatters.printTransactionTitle(tx.resolvedType(), extra)

    val rowsHtml = tx.lineItems.joinToString("") { item ->
        val amtCell = if (showAmounts) "<td>${VyaparFormatters.formatAmount(item.lineTotal, sym, dec, grouping)}</td>" else "<td>-</td>"
        "<tr><td>${item.itemName}</td><td>${VyaparFormatters.formatQty(item.qty, extra.qtyDecimalPlaces)} ${item.unit}</td>$amtCell</tr>"
    }
    val taxIdsHtml = listOfNotNull(
        if (extra.printTinOnSale) settings.gstin.takeIf { it.isNotBlank() }?.let { "GST/TIN: $it" } else null,
        extra.ntnNumber.takeIf { it.isNotBlank() }?.let { "NTN: $it" }
    ).joinToString(" | ")
    val widthStyle = if (thermal) "max-width: 280px; font-family: monospace;" else "max-width: 720px; font-family: sans-serif;"
    val topPad = 16 + extra.printExtraTopSpaces * 8
    val contactHtml = listOfNotNull(
        if (extra.printShowAddress && settings.address.isNotBlank()) settings.address else null,
        if (extra.printShowPhone && settings.phone.isNotBlank()) "Ph: ${settings.phone}" else null,
        if (extra.printShowEmail && settings.email.isNotBlank()) settings.email else null
    ).joinToString(" | ")
    val html = """
        <html><body style="$widthStyle padding: ${topPad}px 16px 16px 16px; color: #111;">
        ${if (extra.printOriginalDuplicate) "<p style=\"text-align:right;font-size:10px;margin:0;\"><b>ORIGINAL FOR RECIPIENT</b></p>" else ""}
        ${if (extra.printCompanyName) "<h2 style=\"margin:0;\">${settings.businessName}</h2>" else ""}
        ${if (contactHtml.isNotBlank()) "<p style=\"margin:2px 0;font-size:12px;\">$contactHtml</p>" else ""}
        ${if (taxIdsHtml.isNotBlank()) "<p style=\"margin:2px 0;font-size:12px;\">$taxIdsHtml</p>" else ""}
        <hr/>
        <p><b>$txTitle #${tx.invoiceNumber}</b> | ${VyaparFormatters.formatReadableDate(tx.dateKey, settings.dateFormat)}</p>
        <p>Party: <b>${tx.partyName}</b></p>
        <table border="1" cellspacing="0" cellpadding="6" style="width:100%; border-collapse:collapse; font-size:12px;">
          <tr><th>Item</th><th>Qty</th><th>Amount</th></tr>
          $rowsHtml
        </table>
        ${if (showAmounts) "<h3>Total: ${VyaparFormatters.formatAmount(tx.totalAmount, sym, dec, grouping)}</h3>" else ""}
        ${if (showAmounts && extra.printShowAmountWords && extra.printWordsFormat != "OFF") "<p>In Words: ${VyaparFormatters.amountInWords(tx.totalAmount, extra.printWordsFormat)}</p>" else ""}
        ${if (extra.printShowDescription && extra.printDescription.isNotBlank()) "<p style=\"font-size:11px;\">${extra.printDescription}</p>" else ""}
        <p style="font-size:11px;">${extra.printTerms}</p>
        <p style="font-size:12px;"><b>${extra.thankYouMessage}</b></p>
        ${if (extra.printShowSignature) "<p style=\"text-align:right; margin-top:24px;\"><b>${extra.printSignatureText}</b></p>" else ""}
        ${if (extra.printAcknowledgement) "<p style=\"font-size:11px;margin-top:16px;\">Receiver's Acknowledgement: _____________________</p>" else ""}
        </body></html>
    """.trimIndent()

    val webView = WebView(context)
    webView.webViewClient = object : WebViewClient() {
        override fun onPageFinished(view: WebView, url: String?) {
            val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
            val jobName = "${settings.businessName}_${tx.invoiceNumber}"
            val adapter = view.createPrintDocumentAdapter(jobName)
            val mediaSize = when {
                thermal -> PrintAttributes.MediaSize.ISO_A6
                extra.printPageSize == "A5" -> PrintAttributes.MediaSize.ISO_A5
                extra.printPageSize == "LETTER" -> PrintAttributes.MediaSize.NA_LETTER
                else -> PrintAttributes.MediaSize.ISO_A4
            }
            val attrs = PrintAttributes.Builder()
                .setMediaSize(mediaSize)
                .build()
            printManager.print(jobName, adapter, attrs)
        }
    }
    webView.loadDataWithBaseURL(null, html, "text/HTML", "UTF-8", null)
}
