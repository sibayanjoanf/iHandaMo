package com.ihandamo.utils;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.os.Environment;

import com.ihandamo.database.DatabaseHelper;
import com.ihandamo.models.EvacuationCenter;
import com.ihandamo.models.FamilyMember;
import com.ihandamo.models.GoBagItem;
import com.ihandamo.models.Hotline;
import com.ihandamo.models.HouseholdProfile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PdfReportGenerator {

    private static final int PAGE_WIDTH  = 595;
    private static final int PAGE_HEIGHT = 842;
    private static final int MARGIN      = 40;
    private static final int LINE_HEIGHT = 20;

    private final Context context;
    private Canvas canvas;
    private PdfDocument document;
    private PdfDocument.Page currentPage;
    private int pageNumber = 1;
    private float y;

    // Paint styles
    private final Paint titlePaint;
    private final Paint headerPaint;
    private final Paint sectionPaint;
    private final Paint bodyPaint;
    private final Paint smallPaint;
    private final Paint redPaint;
    private final Paint linePaint;

    public PdfReportGenerator(Context context) {
        this.context = context;

        titlePaint = new Paint();
        titlePaint.setColor(Color.WHITE);
        titlePaint.setTextSize(22f);
        titlePaint.setFakeBoldText(true);

        headerPaint = new Paint();
        headerPaint.setColor(Color.parseColor("#C0392B"));
        headerPaint.setTextSize(14f);
        headerPaint.setFakeBoldText(true);

        sectionPaint = new Paint();
        sectionPaint.setColor(Color.parseColor("#2C3E50"));
        sectionPaint.setTextSize(12f);
        sectionPaint.setFakeBoldText(true);

        bodyPaint = new Paint();
        bodyPaint.setColor(Color.parseColor("#2C3E50"));
        bodyPaint.setTextSize(11f);

        smallPaint = new Paint();
        smallPaint.setColor(Color.parseColor("#7F8C8D"));
        smallPaint.setTextSize(10f);

        redPaint = new Paint();
        redPaint.setColor(Color.parseColor("#C0392B"));
        redPaint.setTextSize(11f);

        linePaint = new Paint();
        linePaint.setColor(Color.parseColor("#D5D8DC"));
        linePaint.setStrokeWidth(1f);
    }

    public File generate() throws IOException {
        document = new PdfDocument();
        startNewPage();

        DatabaseHelper db = new DatabaseHelper(context);
        HouseholdProfile profile = db.getHouseholdProfile();
        List<FamilyMember> members = db.getAllFamilyMembers();
        List<GoBagItem> gobagItems = db.getGoBagItemsByCategory("Food and Water");
        gobagItems.addAll(db.getGoBagItemsByCategory("Equipment and Documents"));
        int[] progress = db.getGoBagProgress();
        List<EvacuationCenter> centers = db.getAllEvacuationCenters();
        List<Hotline> hotlines = db.getAllHotlines();
        db.close();

        drawCoverHeader(profile);
        drawFamilySection(members);
        drawGoBagSection(gobagItems, progress);
        drawEvacuationSection(centers, profile);
        drawHotlinesSection(hotlines);
        drawFooter();

        document.finishPage(currentPage);

        // Save to file
        File dir = new File(context.getExternalFilesDir(null), "Reports");
        if (!dir.exists()) dir.mkdirs();

        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
                .format(new Date());
        File file = new File(dir, "iHandaMo_Report_" + timestamp + ".pdf");

        FileOutputStream fos = new FileOutputStream(file);
        document.writeTo(fos);
        document.close();
        fos.close();

        return file;
    }

    private void startNewPage() {
        if (currentPage != null) {
            document.finishPage(currentPage);
        }
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(
                PAGE_WIDTH, PAGE_HEIGHT, pageNumber++).create();
        currentPage = document.startPage(pageInfo);
        canvas = currentPage.getCanvas();
        y = MARGIN;
    }

    private void checkNewPage(float needed) {
        if (y + needed > PAGE_HEIGHT - MARGIN) {
            startNewPage();
        }
    }

    // ── COVER HEADER ───────────────────────────────────────────────
    private void drawCoverHeader(HouseholdProfile profile) {
        // Red background header
        Paint bgPaint = new Paint();
        bgPaint.setColor(Color.parseColor("#C0392B"));
        canvas.drawRect(0, 0, PAGE_WIDTH, 110, bgPaint);

        canvas.drawText("iHandaMo", MARGIN, 45, titlePaint);

        Paint subPaint = new Paint();
        subPaint.setColor(Color.WHITE);
        subPaint.setTextSize(12f);
        canvas.drawText("Household Readiness Summary", MARGIN, 65, subPaint);

        String date = new SimpleDateFormat("MMMM dd, yyyy  HH:mm", Locale.getDefault())
                .format(new Date());
        subPaint.setTextSize(10f);
        subPaint.setAlpha(180);
        canvas.drawText("Date created: " + date, MARGIN, 85, subPaint);

        y = 125f;

        if (profile != null) {
            drawText("Household: " + profile.getHouseholdName(), sectionPaint);
            drawText("Head of Household: " + profile.getHeadOfHousehold(), bodyPaint);
            drawText("Address: " + profile.getAddressStreet() + ", Brgy. "
                    + profile.getAddressBarangay() + ", " + profile.getAddressMunicipality()
                    + ", " + profile.getAddressProvince(), bodyPaint);
            drawText("Contact Number: " + profile.getContactNumber(), bodyPaint);
        }

        drawDivider();
    }

    // ── FAMILY SECTION ─────────────────────────────────────────────
    private void drawFamilySection(List<FamilyMember> members) {
        checkNewPage(40);
        drawSectionHeader("FAMILY MEMBERS  (" + members.size() + ")");

        if (members.isEmpty()) {
            drawText("No members found.", smallPaint);
        } else {
            for (FamilyMember m : members) {
                checkNewPage(70);
                drawText("• " + m.getName()
                        + (m.getNickname() != null && !m.getNickname().isEmpty()
                        ? "  (\"" + m.getNickname() + "\")" : ""), sectionPaint);
                drawText("  Age: " + m.getAge()
                        + "   Sex: " + orDash(m.getGender())
                        + "   Blood Type: " + orDash(m.getBloodType()), bodyPaint);
                if (m.getMedicalConditions() != null && !m.getMedicalConditions().isEmpty()) {
                    drawText("  Condition: " + m.getMedicalConditions(), redPaint);
                }
                if (m.getMedications() != null && !m.getMedications().isEmpty()) {
                    drawText("  Medication: " + m.getMedications(), bodyPaint);
                }
                drawText("  EC: " + orDash(m.getEmergencyContactName())
                        + "  |  " + orDash(m.getEmergencyContactNumber()), smallPaint);
                y += 6;
            }
        }
        drawDivider();
    }

    // ── GO-BAG SECTION ─────────────────────────────────────────────
    private void drawGoBagSection(List<GoBagItem> items, int[] progress) {
        checkNewPage(40);
        int packed = progress[0], total = progress[1];
        int pct = total > 0 ? (packed * 100) / total : 0;
        drawSectionHeader("GO-BAG CHECKLIST  (" + packed + "/" + total + " — " + pct + "%)");

        // Progress bar
        Paint barBg = new Paint();
        barBg.setColor(Color.parseColor("#D5D8DC"));
        canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + 8, barBg);
        Paint barFg = new Paint();
        barFg.setColor(Color.parseColor("#C0392B"));
        float fillWidth = (PAGE_WIDTH - MARGIN * 2) * pct / 100f;
        canvas.drawRect(MARGIN, y, MARGIN + fillWidth, y + 8, barFg);
        y += 16;

        String currentCat = "";
        for (GoBagItem item : items) {
            checkNewPage(18);
            if (!item.getCategory().equals(currentCat)) {
                currentCat = item.getCategory();
                y += 4;
                drawText(currentCat, headerPaint);
            }
            String status = item.isPacked() ? "☑" : "☐";
            Paint p = item.isPacked() ? smallPaint : bodyPaint;
            drawText("  " + status + "  " + item.getItemName(), p);
        }

        // Missing items
        checkNewPage(30);
        y += 6;
        drawText("Not Yet Packed:", headerPaint);
        boolean anyMissing = false;
        for (GoBagItem item : items) {
            if (!item.isPacked()) {
                checkNewPage(16);
                drawText("  ✗  " + item.getItemName(), redPaint);
                anyMissing = true;
            }
        }
        if (!anyMissing) {
            drawText("  ✓  Everything is packed!", bodyPaint);
        }
        drawDivider();
    }

    // ── EVACUATION SECTION ─────────────────────────────────────────
    private void drawEvacuationSection(List<EvacuationCenter> centers,
                                       HouseholdProfile profile) {
        checkNewPage(40);
        drawSectionHeader("EVACUATION CENTERS — MANILA");

        String barangay = profile != null ? profile.getAddressBarangay() : "";
        boolean hasLocal = false;

        if (!barangay.isEmpty()) {
            for (EvacuationCenter c : centers) {
                if (c.getBarangay().toLowerCase()
                        .contains(barangay.toLowerCase())) {
                    checkNewPage(40);
                    if (!hasLocal) {
                        drawText("In your Barangay (" + barangay + "):", sectionPaint);
                        hasLocal = true;
                    }
                    drawEvacuationEntry(c);
                }
            }
        }

        // Show first 5 centers
        drawText("All centers (5):", sectionPaint);
        int count = 0;
        for (EvacuationCenter c : centers) {
            if (count >= 5) break;
            checkNewPage(40);
            drawEvacuationEntry(c);
            count++;
        }
        drawDivider();
    }

    private void drawEvacuationEntry(EvacuationCenter c) {
        drawText("• " + c.getCenterName(), sectionPaint);
        drawText("  Brgy. " + c.getBarangay() + "  |  " + c.getDistrict(), bodyPaint);
        drawText("  " + c.getAddress(), smallPaint);
        drawText("  Capacity: " + c.getCapacity() + " people", smallPaint);
        y += 4;
    }

    // ── HOTLINES SECTION ───────────────────────────────────────────
    private void drawHotlinesSection(List<Hotline> hotlines) {
        checkNewPage(40);
        drawSectionHeader("EMERGENCY HOTLINE");

        String currentCat = "";
        for (Hotline h : hotlines) {
            checkNewPage(24);
            if (!h.getCategory().equals(currentCat)) {
                currentCat = h.getCategory();
                y += 4;
                drawText(currentCat.equals("User-Added")
                        ? "My Hotline" : currentCat, headerPaint);
            }
            drawText("  " + h.getStationName()
                    + "  —  " + h.getContactNumber(), bodyPaint);
        }
    }

    // ── FOOTER ─────────────────────────────────────────────────────
    private void drawFooter() {
        Paint footPaint = new Paint();
        footPaint.setColor(Color.parseColor("#95A5A6"));
        footPaint.setTextSize(9f);
        canvas.drawLine(MARGIN, PAGE_HEIGHT - 30,
                PAGE_WIDTH - MARGIN, PAGE_HEIGHT - 30, linePaint);
        canvas.drawText("iHandaMo — Household Resilience & Preparedness  |  " +
                "For emergency use only.", MARGIN, PAGE_HEIGHT - 15, footPaint);
    }

    // ── HELPERS ────────────────────────────────────────────────────
    private void drawSectionHeader(String text) {
        checkNewPage(28);
        Paint bgPaint = new Paint();
        bgPaint.setColor(Color.parseColor("#FADBD8"));
        canvas.drawRect(MARGIN, y - 14, PAGE_WIDTH - MARGIN, y + 6, bgPaint);
        canvas.drawText(text, MARGIN + 4, y, headerPaint);
        y += 14;
    }

    private void drawText(String text, Paint paint) {
        checkNewPage(LINE_HEIGHT);
        // Word wrap for long text
        if (paint.measureText(text) > PAGE_WIDTH - MARGIN * 2) {
            int breakAt = text.length();
            while (breakAt > 0 &&
                    paint.measureText(text.substring(0, breakAt)) > PAGE_WIDTH - MARGIN * 2) {
                breakAt--;
            }
            canvas.drawText(text.substring(0, breakAt), MARGIN, y, paint);
            y += LINE_HEIGHT;
            drawText(text.substring(breakAt).trim(), paint);
        } else {
            canvas.drawText(text, MARGIN, y, paint);
            y += LINE_HEIGHT;
        }
    }

    private void drawDivider() {
        y += 8;
        checkNewPage(16);
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, linePaint);
        y += 14;
    }

    private String orDash(String val) {
        return (val == null || val.isEmpty()) ? "—" : val;
    }
}