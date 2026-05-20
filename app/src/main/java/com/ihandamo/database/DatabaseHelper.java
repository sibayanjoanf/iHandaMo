package com.ihandamo.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.ihandamo.models.EvacuationCenter;
import com.ihandamo.models.FamilyMember;
import com.ihandamo.models.GoBagItem;
import com.ihandamo.models.Hotline;
import com.ihandamo.models.HouseholdProfile;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "ihandamo.db";
    private static final int DB_VERSION = 1;

    // Table names
    public static final String TABLE_HOUSEHOLD = "household_profile";
    public static final String TABLE_MEMBERS = "family_members";
    public static final String TABLE_GOBAG = "gobag_checklist";
    public static final String TABLE_EVACUATION = "evacuation_centers";
    public static final String TABLE_HOTLINES = "emergency_hotlines";

    // Common column
    public static final String COL_ID = "id";

    // household_profile columns
    public static final String COL_HOUSEHOLD_NAME = "household_name";
    public static final String COL_ADDRESS_STREET = "address_street";
    public static final String COL_ADDRESS_BARANGAY = "address_barangay";
    public static final String COL_ADDRESS_MUNI = "address_municipality";
    public static final String COL_ADDRESS_PROVINCE = "address_province";
    public static final String COL_HEAD = "head_of_household";
    public static final String COL_CONTACT = "contact_number";
    public static final String COL_PIN_HASH = "pin_hash";
    public static final String COL_CREATED_AT = "created_at";

    // family_members columns
    public static final String COL_NAME = "name";
    public static final String COL_NICKNAME = "nickname";
    public static final String COL_AGE = "age";
    public static final String COL_GENDER = "gender";
    public static final String COL_BLOOD_TYPE = "blood_type";
    public static final String COL_MEDICAL_CONDITIONS = "medical_conditions";
    public static final String COL_MEDICATIONS = "medications";
    public static final String COL_EMERGENCY_CONTACT_NAME = "emergency_contact_name";
    public static final String COL_EMERGENCY_CONTACT_NUM = "emergency_contact_number";
    public static final String COL_PHOTO_PATH = "photo_path";

    // gobag_checklist columns
    public static final String COL_CATEGORY = "category";
    public static final String COL_ITEM_NAME = "item_name";
    public static final String COL_IS_PACKED = "is_packed";
    public static final String COL_IS_DEFAULT = "is_default";
    public static final String COL_QUANTITY_NOTE = "quantity_note";

    // evacuation_centers columns
    public static final String COL_CENTER_NAME = "center_name";
    public static final String COL_BARANGAY = "barangay";
    public static final String COL_DISTRICT = "district";
    public static final String COL_ADDRESS = "address";
    public static final String COL_CAPACITY = "capacity";
    public static final String COL_NOTES = "notes";

    // emergency_hotlines columns
    public static final String COL_STATION_NAME = "station_name";
    public static final String COL_DESCRIPTION = "description";

    // CREATE TABLE statements
    private static final String CREATE_HOUSEHOLD =
            "CREATE TABLE " + TABLE_HOUSEHOLD + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_HOUSEHOLD_NAME + " TEXT NOT NULL, " +
                    COL_ADDRESS_STREET + " TEXT, " +
                    COL_ADDRESS_BARANGAY + " TEXT, " +
                    COL_ADDRESS_MUNI + " TEXT, " +
                    COL_ADDRESS_PROVINCE + " TEXT, " +
                    COL_HEAD + " TEXT, " +
                    COL_CONTACT + " TEXT, " +
                    COL_PIN_HASH + " TEXT NOT NULL, " +
                    COL_CREATED_AT + " TEXT)";

    private static final String CREATE_MEMBERS =
            "CREATE TABLE " + TABLE_MEMBERS + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_NAME + " TEXT NOT NULL, " +
                    COL_NICKNAME + " TEXT, " +
                    COL_AGE + " INTEGER, " +
                    COL_GENDER + " TEXT, " +
                    COL_BLOOD_TYPE + " TEXT, " +
                    COL_MEDICAL_CONDITIONS + " TEXT, " +
                    COL_MEDICATIONS + " TEXT, " +
                    COL_EMERGENCY_CONTACT_NAME + " TEXT, " +
                    COL_EMERGENCY_CONTACT_NUM + " TEXT, " +
                    COL_PHOTO_PATH + " TEXT)";

    private static final String CREATE_GOBAG =
            "CREATE TABLE " + TABLE_GOBAG + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_CATEGORY + " TEXT NOT NULL, " +
                    COL_ITEM_NAME + " TEXT NOT NULL, " +
                    COL_IS_PACKED + " INTEGER DEFAULT 0, " +
                    COL_IS_DEFAULT + " INTEGER DEFAULT 1, " +
                    COL_QUANTITY_NOTE + " TEXT)";

    private static final String CREATE_EVACUATION =
            "CREATE TABLE " + TABLE_EVACUATION + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_CENTER_NAME + " TEXT NOT NULL, " +
                    COL_BARANGAY + " TEXT, " +
                    COL_DISTRICT + " TEXT, " +
                    COL_ADDRESS + " TEXT, " +
                    COL_CAPACITY + " INTEGER, " +
                    COL_CONTACT + " TEXT, " +
                    COL_NOTES + " TEXT)";

    private static final String CREATE_HOTLINES =
            "CREATE TABLE " + TABLE_HOTLINES + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_CATEGORY + " TEXT NOT NULL, " +
                    COL_STATION_NAME + " TEXT NOT NULL, " +
                    COL_DESCRIPTION + " TEXT, " +
                    COL_CONTACT + " TEXT, " +
                    COL_IS_DEFAULT + " INTEGER DEFAULT 1)";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_HOUSEHOLD);
        db.execSQL(CREATE_MEMBERS);
        db.execSQL(CREATE_GOBAG);
        db.execSQL(CREATE_EVACUATION);
        db.execSQL(CREATE_HOTLINES);
        seedGoBagItems(db);
        seedEvacuationCenters(db);
        seedHotlines(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HOUSEHOLD);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MEMBERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_GOBAG);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EVACUATION);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HOTLINES);
        onCreate(db);
    }

    private void seedGoBagItems(SQLiteDatabase db) {
        String[][] foodItems = {
                {"Food and Water", "Bottled Water (3-day supply)", "3 liters per person per day"},
                {"Food and Water", "Canned Goods", "3-day supply"},
                {"Food and Water", "Energy Bars / Biscuits", "For quick meals"},
                {"Food and Water", "Instant Food (Noodles, etc.)", "Easy to prepare"},
                {"Food and Water", "Baby Formula / Milk", "If there is an infant in the family"},
                {"Food and Water", "Water Purification Tablets", "For emergencies"},
                {"Food and Water", "Manual Can Opener", "For canned goods"},
                {"Food and Water", "Disposable Spoons and Forks", ""},
        };

        String[][] equipItems = {
                {"Equipment and Documents", "Flashlight and Extra Batteries", ""},
                {"Equipment and Documents", "First Aid Kit", "Includes medicine, bandages, antiseptic"},
                {"Equipment and Documents", "Prescription Medicine", "At least a 7-day supply"},
                {"Equipment and Documents", "Face Masks", "At least 5 pieces"},
                {"Equipment and Documents", "Whistle", "For signaling help"},
                {"Equipment and Documents", "Raincoat or Poncho", "1 per member"},
                {"Equipment and Documents", "Blankets and Change of Clothes", "3-day supply"},
                {"Equipment and Documents", "Portable Charger / Power Bank", ""},
                {"Equipment and Documents", "Cash (Small Denominations)", "In case ATMs are unavailable"},
                {"Equipment and Documents", "Birth Certificate (Photocopy)", ""},
                {"Equipment and Documents", "Valid ID (Photocopy)", ""},
                {"Equipment and Documents", "Land Title / Lease Contract (Photocopy)", ""},
                {"Equipment and Documents", "Insurance Documents (Photocopy)", ""},
                {"Equipment and Documents", "Emergency Contact List (Printed)", ""},
        };

        for (String[] item : foodItems) {
            ContentValues cv = new ContentValues();
            cv.put(COL_CATEGORY, item[0]);
            cv.put(COL_ITEM_NAME, item[1]);
            cv.put(COL_IS_PACKED, 0);
            cv.put(COL_IS_DEFAULT, 1);
            cv.put(COL_QUANTITY_NOTE, item[2]);
            db.insert(TABLE_GOBAG, null, cv);
        }

        for (String[] item : equipItems) {
            ContentValues cv = new ContentValues();
            cv.put(COL_CATEGORY, item[0]);
            cv.put(COL_ITEM_NAME, item[1]);
            cv.put(COL_IS_PACKED, 0);
            cv.put(COL_IS_DEFAULT, 1);
            cv.put(COL_QUANTITY_NOTE, item[2]);
            db.insert(TABLE_GOBAG, null, cv);
        }
    }

    // ─── PREDEFINE D VACUATION CENTERS (Manila City) ────────────────────
    private void seedEvacuationCenters(SQLiteDatabase db) {
        String[][] centers = {
                {"Tondo Elementary School", "Tondo", "1st District", "Kagitingan St., Tondo, Manila", "1500", "", ""},
                {"Tondo High School", "Tondo", "1st District", "Honorio Lopez Blvd., Tondo, Manila", "2000", "", ""},
                {"Baseco Elementary School", "Tondo", "1st District", "Baseco Compound, Tondo, Manila", "800", "", "Malapit sa baybay-dagat"},
                {"Binondo Elementary School", "Binondo", "2nd District", "Ongpin St., Binondo, Manila", "600", "", ""},
                {"Sta. Cruz Elementary School", "Sta. Cruz", "2nd District", "Legarda St., Sta. Cruz, Manila", "1000", "", ""},
                {"Quiapo Elementary School", "Quiapo", "2nd District", "Hidalgo St., Quiapo, Manila", "700", "", ""},
                {"Sampaloc Elementary School", "Sampaloc", "3rd District", "P. Noval St., Sampaloc, Manila", "1200", "", ""},
                {"University of the East", "Sampaloc", "3rd District", "Claro M. Recto Ave., Sampaloc, Manila", "3000", "", "Malaking kapasidad"},
                {"Sta. Mesa Elementary School", "Sta. Mesa", "3rd District", "Ramon Magsaysay Blvd., Sta. Mesa, Manila", "900", "", ""},
                {"Pandacan Elementary School", "Pandacan", "4th District", "Bustillos St., Pandacan, Manila", "800", "", ""},
                {"Paco Elementary School", "Paco", "4th District", "Paz St., Paco, Manila", "750", "", ""},
                {"Malate Elementary School", "Malate", "5th District", "Remedios St., Malate, Manila", "1000", "", ""},
                {"Singalong Elementary School", "Singalong", "5th District", "Singalong St., Manila", "600", "", ""},
                {"Ermita Elementary School", "Ermita", "5th District", "M.H. Del Pilar St., Ermita, Manila", "500", "", ""},
                {"Intramuros Barangay Hall", "Intramuros", "5th District", "Real St., Intramuros, Manila", "400", "", ""},
                {"San Andres Bukid Elem. School", "San Andres", "5th District", "San Andres St., Manila", "700", "", ""},
                {"Punta Elementary School", "Punta", "6th District", "Paz Guazon St., Punta, Manila", "600", "", ""},
                {"Sta. Ana Elementary School", "Sta. Ana", "6th District", "Sta. Ana Ave., Manila", "900", "", ""},
                {"Peñafrancia Elementary School", "Peñafrancia", "6th District", "Peñafrancia Ave., Manila", "700", "", ""},
                {"Rizal Memorial Sports Complex", "Malate", "5th District", "Pablo Ocampo Sr. St., Malate, Manila", "5000", "", "Pinakamalaking kapasidad sa Maynila"},
        };

        for (String[] c : centers) {
            ContentValues cv = new ContentValues();
            cv.put(COL_CENTER_NAME, c[0]);
            cv.put(COL_BARANGAY, c[1]);
            cv.put(COL_DISTRICT, c[2]);
            cv.put(COL_ADDRESS, c[3]);
            cv.put(COL_CAPACITY, Integer.parseInt(c[4]));
            cv.put(COL_CONTACT, c[5]);
            cv.put(COL_NOTES, c[6]);
            db.insert(TABLE_EVACUATION, null, cv);
        }
    }

    // ─── PREDEFINED EMERGENCY HOTLINES ──────────────────────────────────
    private void seedHotlines(SQLiteDatabase db) {
        String[][] hotlines = {
                {"Government", "NDRRMC", "National Disaster Risk Reduction & Management Council", "911"},
                {"Government", "Manila DRRMO", "Manila City Disaster Risk Reduction & Management Office", "8527-9740"},
                {"Government", "Manila City Hall", "Manila City Government Office", "8527-3521"},
                {"Medical", "Philippine Red Cross", "Emergency medical response and blood bank", "143"},
                {"Medical", "DOH Hotline", "Department of Health", "1555"},
                {"Medical", "Manila Health Dept.", "Manila City Health Office", "8711-9501"},
                {"Fire", "Bureau of Fire Protection", "National fire emergency hotline", "8426-0219"},
                {"Fire", "Manila BFP", "Bureau of Fire Protection - Manila", "8527-3535"},
                {"Police", "PNP Emergency Hotline", "Philippine National Police", "911"},
                {"Police", "Manila Police District", "MPD Headquarters", "8523-7401"},
                {"Government", "PAGASA", "Weather forecasts and warnings", "8284-0800"},
                {"Medical", "Philippine General Hospital", "PGH Emergency Room", "8554-8400"},
        };

        for (String[] h : hotlines) {
            ContentValues cv = new ContentValues();
            cv.put(COL_CATEGORY, h[0]);
            cv.put(COL_STATION_NAME, h[1]);
            cv.put(COL_DESCRIPTION, h[2]);
            cv.put(COL_CONTACT, h[3]);
            cv.put(COL_IS_DEFAULT, 1);
            db.insert(TABLE_HOTLINES, null, cv);
        }
    }

    // HOUSEHOLD PROFILE
    public long saveHouseholdProfile(HouseholdProfile profile) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_HOUSEHOLD_NAME,   profile.getHouseholdName());
        cv.put(COL_ADDRESS_STREET,   profile.getAddressStreet());
        cv.put(COL_ADDRESS_BARANGAY, profile.getAddressBarangay());
        cv.put(COL_ADDRESS_MUNI,     profile.getAddressMunicipality());
        cv.put(COL_ADDRESS_PROVINCE, profile.getAddressProvince());
        cv.put(COL_HEAD,             profile.getHeadOfHousehold());
        cv.put(COL_CONTACT,          profile.getContactNumber());
        cv.put(COL_PIN_HASH,         profile.getPinHash());
        cv.put(COL_CREATED_AT,       profile.getCreatedAt());
        long result = db.insert(TABLE_HOUSEHOLD, null, cv);
        db.close();
        return result;
    }

    public HouseholdProfile getHouseholdProfile() {
        SQLiteDatabase db = this.getReadableDatabase();
        HouseholdProfile profile = null;
        Cursor cursor = db.query(TABLE_HOUSEHOLD, null, null, null, null, null, null, "1");
        if (cursor.moveToFirst()) {
            profile = new HouseholdProfile();
            profile.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
            profile.setHouseholdName(cursor.getString(cursor.getColumnIndexOrThrow(COL_HOUSEHOLD_NAME)));
            profile.setAddressStreet(cursor.getString(cursor.getColumnIndexOrThrow(COL_ADDRESS_STREET)));
            profile.setAddressBarangay(cursor.getString(cursor.getColumnIndexOrThrow(COL_ADDRESS_BARANGAY)));
            profile.setAddressMunicipality(cursor.getString(cursor.getColumnIndexOrThrow(COL_ADDRESS_MUNI)));
            profile.setAddressProvince(cursor.getString(cursor.getColumnIndexOrThrow(COL_ADDRESS_PROVINCE)));
            profile.setHeadOfHousehold(cursor.getString(cursor.getColumnIndexOrThrow(COL_HEAD)));
            profile.setContactNumber(cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACT)));
            profile.setPinHash(cursor.getString(cursor.getColumnIndexOrThrow(COL_PIN_HASH)));
            profile.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow(COL_CREATED_AT)));
        }
        cursor.close();
        db.close();
        return profile;
    }

    public boolean isHouseholdRegistered() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_HOUSEHOLD, new String[]{COL_ID}, null, null, null, null, null, "1");
        boolean exists = cursor.moveToFirst();
        cursor.close();
        db.close();
        return exists;
    }

    public int updatePinHash(String newPinHash) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_PIN_HASH, newPinHash);
        int rows = db.update(TABLE_HOUSEHOLD, cv, null, null);
        db.close();
        return rows;
    }

    // FAMILY MEMBERS
    public long addFamilyMember(FamilyMember member) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_NAME,                   member.getName());
        cv.put(COL_NICKNAME,               member.getNickname());
        cv.put(COL_AGE,                    member.getAge());
        cv.put(COL_GENDER,                 member.getGender());
        cv.put(COL_BLOOD_TYPE,             member.getBloodType());
        cv.put(COL_MEDICAL_CONDITIONS,     member.getMedicalConditions());
        cv.put(COL_MEDICATIONS,            member.getMedications());
        cv.put(COL_EMERGENCY_CONTACT_NAME, member.getEmergencyContactName());
        cv.put(COL_EMERGENCY_CONTACT_NUM,  member.getEmergencyContactNumber());
        cv.put(COL_PHOTO_PATH,             member.getPhotoPath());
        long result = db.insert(TABLE_MEMBERS, null, cv);
        db.close();
        return result;
    }

    public List<FamilyMember> getAllFamilyMembers() {
        List<FamilyMember> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_MEMBERS, null, null, null, null, null, COL_NAME + " ASC");
        if (cursor.moveToFirst()) {
            do {
                FamilyMember m = new FamilyMember();
                m.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
                m.setName(cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME)));
                m.setNickname(cursor.getString(cursor.getColumnIndexOrThrow(COL_NICKNAME)));
                m.setAge(cursor.getInt(cursor.getColumnIndexOrThrow(COL_AGE)));
                m.setGender(cursor.getString(cursor.getColumnIndexOrThrow(COL_GENDER)));
                m.setBloodType(cursor.getString(cursor.getColumnIndexOrThrow(COL_BLOOD_TYPE)));
                m.setMedicalConditions(cursor.getString(cursor.getColumnIndexOrThrow(COL_MEDICAL_CONDITIONS)));
                m.setMedications(cursor.getString(cursor.getColumnIndexOrThrow(COL_MEDICATIONS)));
                m.setEmergencyContactName(cursor.getString(cursor.getColumnIndexOrThrow(COL_EMERGENCY_CONTACT_NAME)));
                m.setEmergencyContactNumber(cursor.getString(cursor.getColumnIndexOrThrow(COL_EMERGENCY_CONTACT_NUM)));
                m.setPhotoPath(cursor.getString(cursor.getColumnIndexOrThrow(COL_PHOTO_PATH)));
                list.add(m);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public int updateFamilyMember(FamilyMember member) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_NAME,                   member.getName());
        cv.put(COL_NICKNAME,               member.getNickname());
        cv.put(COL_AGE,                    member.getAge());
        cv.put(COL_GENDER,                 member.getGender());
        cv.put(COL_BLOOD_TYPE,             member.getBloodType());
        cv.put(COL_MEDICAL_CONDITIONS,     member.getMedicalConditions());
        cv.put(COL_MEDICATIONS,            member.getMedications());
        cv.put(COL_EMERGENCY_CONTACT_NAME, member.getEmergencyContactName());
        cv.put(COL_EMERGENCY_CONTACT_NUM,  member.getEmergencyContactNumber());
        cv.put(COL_PHOTO_PATH,             member.getPhotoPath());
        int rows = db.update(TABLE_MEMBERS, cv, COL_ID + "=?", new String[]{String.valueOf(member.getId())});
        db.close();
        return rows;
    }

    public int deleteFamilyMember(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_MEMBERS, COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    // GO-BAG CHECKLIST
    public List<GoBagItem> getGoBagItemsByCategory(String category) {
        List<GoBagItem> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_GOBAG, null, COL_CATEGORY + "=?",
                new String[]{category}, null, null, COL_IS_PACKED + " ASC, " + COL_ITEM_NAME + " ASC");
        if (cursor.moveToFirst()) {
            do {
                GoBagItem item = new GoBagItem();
                item.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
                item.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY)));
                item.setItemName(cursor.getString(cursor.getColumnIndexOrThrow(COL_ITEM_NAME)));
                item.setPacked(cursor.getInt(cursor.getColumnIndexOrThrow(COL_IS_PACKED)) == 1);
                item.setDefault(cursor.getInt(cursor.getColumnIndexOrThrow(COL_IS_DEFAULT)) == 1);
                item.setQuantityNote(cursor.getString(cursor.getColumnIndexOrThrow(COL_QUANTITY_NOTE)));
                list.add(item);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public int toggleGoBagItem(int id, boolean isPacked) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_IS_PACKED, isPacked ? 1 : 0);
        int rows = db.update(TABLE_GOBAG, cv, COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    public long addCustomGoBagItem(GoBagItem item) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_CATEGORY,      item.getCategory());
        cv.put(COL_ITEM_NAME,     item.getItemName());
        cv.put(COL_IS_PACKED,     0);
        cv.put(COL_IS_DEFAULT,    0);
        cv.put(COL_QUANTITY_NOTE, item.getQuantityNote());
        long result = db.insert(TABLE_GOBAG, null, cv);
        db.close();
        return result;
    }

    public int deleteCustomGoBagItem(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_GOBAG, COL_ID + "=? AND " + COL_IS_DEFAULT + "=0",
                new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    public int[] getGoBagProgress() {
        SQLiteDatabase db = this.getReadableDatabase();
        int packed = 0, total = 0;
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_GOBAG, null);
        if (cursor.moveToFirst()) total = cursor.getInt(0);
        cursor.close();
        cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_GOBAG + " WHERE " + COL_IS_PACKED + "=1", null);
        if (cursor.moveToFirst()) packed = cursor.getInt(0);
        cursor.close();
        db.close();
        return new int[]{packed, total};
    }

    // EVACUATION CENTERS
    public List<EvacuationCenter> getAllEvacuationCenters() {
        return searchEvacuationCenters("", "Lahat");
    }

    public List<EvacuationCenter> searchEvacuationCenters(String query, String district) {
        List<EvacuationCenter> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = "";
        List<String> args = new ArrayList<>();

        if (!query.isEmpty()) {
            selection += "(" + COL_CENTER_NAME + " LIKE ? OR " + COL_BARANGAY + " LIKE ?)";
            args.add("%" + query + "%");
            args.add("%" + query + "%");
        }
        if (!district.equals("Lahat")) {
            if (!selection.isEmpty()) selection += " AND ";
            selection += COL_DISTRICT + "=?";
            args.add(district);
        }

        Cursor cursor = db.query(TABLE_EVACUATION, null,
                selection.isEmpty() ? null : selection,
                args.isEmpty() ? null : args.toArray(new String[0]),
                null, null, COL_BARANGAY + " ASC");

        if (cursor.moveToFirst()) {
            do {
                EvacuationCenter center = new EvacuationCenter();
                center.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
                center.setCenterName(cursor.getString(cursor.getColumnIndexOrThrow(COL_CENTER_NAME)));
                center.setBarangay(cursor.getString(cursor.getColumnIndexOrThrow(COL_BARANGAY)));
                center.setDistrict(cursor.getString(cursor.getColumnIndexOrThrow(COL_DISTRICT)));
                center.setAddress(cursor.getString(cursor.getColumnIndexOrThrow(COL_ADDRESS)));
                center.setCapacity(cursor.getInt(cursor.getColumnIndexOrThrow(COL_CAPACITY)));
                center.setContactNumber(cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACT)));
                center.setNotes(cursor.getString(cursor.getColumnIndexOrThrow(COL_NOTES)));
                list.add(center);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    // EMERGENCY HOTLINES
    public List<Hotline> getAllHotlines() {
        List<Hotline> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_HOTLINES, null, null, null, null, null,
                COL_CATEGORY + " ASC, " + COL_STATION_NAME + " ASC");
        if (cursor.moveToFirst()) {
            do {
                Hotline h = new Hotline();
                h.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
                h.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY)));
                h.setStationName(cursor.getString(cursor.getColumnIndexOrThrow(COL_STATION_NAME)));
                h.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION)));
                h.setContactNumber(cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACT)));
                h.setDefault(cursor.getInt(cursor.getColumnIndexOrThrow(COL_IS_DEFAULT)) == 1);
                list.add(h);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public long addCustomHotline(Hotline hotline) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_CATEGORY,     hotline.getCategory());
        cv.put(COL_STATION_NAME, hotline.getStationName());
        cv.put(COL_DESCRIPTION,  hotline.getDescription());
        cv.put(COL_CONTACT,      hotline.getContactNumber());
        cv.put(COL_IS_DEFAULT,   0);
        long result = db.insert(TABLE_HOTLINES, null, cv);
        db.close();
        return result;
    }

    public int updateHotline(Hotline hotline) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_CATEGORY,     hotline.getCategory());
        cv.put(COL_STATION_NAME, hotline.getStationName());
        cv.put(COL_DESCRIPTION,  hotline.getDescription());
        cv.put(COL_CONTACT,      hotline.getContactNumber());
        int rows = db.update(TABLE_HOTLINES, cv, COL_ID + "=? AND " + COL_IS_DEFAULT + "=0",
                new String[]{String.valueOf(hotline.getId())});
        db.close();
        return rows;
    }

    public int deleteHotline(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_HOTLINES, COL_ID + "=? AND " + COL_IS_DEFAULT + "=0",
                new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }
}
