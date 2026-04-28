package com.svcet.campus.utils;

import android.graphics.Bitmap;
import android.graphics.Color;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import java.util.HashMap;
import java.util.Map;

/**
 * Utility class for generating QR code Bitmaps using ZXing.
 *
 * The QR code encodes a student's roll number as a string.
 * During check-in, the organizer scans this QR to verify attendance.
 *
 * OOP Concepts: Utility class, Encapsulation, Exception Handling
 *               (WriterException caught and wrapped)
 */
public class QRUtils {

    // Standard QR code size in pixels
    private static final int QR_SIZE = 600;

    // Private constructor — never instantiated
    private QRUtils() {}

    /**
     * Generates a QR code Bitmap encoding the given content string.
     *
     * The content is typically: "SVCET_CHECKIN:{rollNo}:{eventId}"
     * This format lets the scanner extract both pieces of info.
     *
     * OOP Concept: Exception Handling — WriterException caught,
     *              null returned as graceful fallback
     *
     * @param content the string to encode in the QR code
     * @return Bitmap of the QR code, or null if generation fails
     */
    public static Bitmap generateQRCode(String content) {

        // Configure QR encoding hints
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
        hints.put(EncodeHintType.MARGIN, 2);
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");

        try {
            QRCodeWriter writer    = new QRCodeWriter();
            BitMatrix bitMatrix    = writer.encode(
                    content,
                    BarcodeFormat.QR_CODE,
                    QR_SIZE,
                    QR_SIZE,
                    hints);

            // Convert BitMatrix → Bitmap
            Bitmap bitmap = Bitmap.createBitmap(
                    QR_SIZE, QR_SIZE, Bitmap.Config.RGB_565);

            for (int x = 0; x < QR_SIZE; x++) {
                for (int y = 0; y < QR_SIZE; y++) {
                    // Black pixel for set bits, white for unset
                    bitmap.setPixel(x, y,
                            bitMatrix.get(x, y) ? Color.BLACK : Color.WHITE);
                }
            }

            return bitmap;

        } catch (WriterException e) {
            // QR generation failed — log and return null
            android.util.Log.e("QRUtils",
                    "QR generation failed: " + e.getMessage());
            return null;
        }
    }

    /**
     * Builds the standardized QR content string for check-in.
     * Format: "SVCET_CHECKIN:{rollNo}:{eventId}"
     *
     * The organizer's scanner reads this format to extract
     * roll number and event ID in one scan.
     *
     * @param rollNo  student's roll number
     * @param eventId the event being attended
     * @return formatted QR content string
     */
    public static String buildQRContent(String rollNo, String eventId) {
        return "SVCET_CHECKIN:" + rollNo + ":" + eventId;
    }

    /**
     * Parses a scanned QR string back into its components.
     * Returns a String array: [rollNo, eventId] or null if invalid format.
     *
     * @param scannedContent the raw string from QR scan
     * @return String[] {rollNo, eventId} or null if format invalid
     */
    public static String[] parseQRContent(String scannedContent) {
        if (scannedContent == null
                || !scannedContent.startsWith("SVCET_CHECKIN:")) {
            return null;
        }

        // Remove prefix and split
        String payload = scannedContent.replace("SVCET_CHECKIN:", "");
        String[] parts = payload.split(":");

        if (parts.length != 2) return null;

        return parts; // [0] = rollNo, [1] = eventId
    }
}