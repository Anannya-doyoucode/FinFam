package com.example.finfam.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.finfam.model.FamilyGroup
import com.example.finfam.model.FamilyMember
import com.example.finfam.model.SavingsGoal
import com.example.finfam.model.Transaction
import com.example.finfam.model.User
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "finfam.db"
        const val DATABASE_VERSION = 1

        // Table 1: Users
        const val TABLE_USERS = "users"
        const val COL_USER_ID = "id"
        const val COL_USER_FULL_NAME = "full_name"
        const val COL_USER_EMAIL = "email"
        const val COL_USER_PASSWORD = "password"
        const val COL_USER_CREATED_AT = "created_at"

        // Table 2: Transactions
        const val TABLE_TRANSACTIONS = "transactions"
        const val COL_TRANS_ID = "id"
        const val COL_TRANS_USER_ID = "user_id"
        const val COL_TRANS_TITLE = "title"
        const val COL_TRANS_AMOUNT = "amount"
        const val COL_TRANS_TYPE = "type" // INCOME or EXPENSE
        const val COL_TRANS_CATEGORY = "category"
        const val COL_TRANS_DATE = "date"
        const val COL_TRANS_DESCRIPTION = "description"
        const val COL_TRANS_CREATED_AT = "created_at"

        // Table 3: Savings Goals
        const val TABLE_SAVINGS_GOALS = "savings_goals"
        const val COL_GOAL_ID = "id"
        const val COL_GOAL_USER_ID = "user_id"
        const val COL_GOAL_NAME = "name"
        const val COL_GOAL_TARGET_AMOUNT = "target_amount"
        const val COL_GOAL_SAVED_AMOUNT = "saved_amount"
        const val COL_GOAL_DEADLINE = "deadline"
        const val COL_GOAL_CREATED_AT = "created_at"

        // Table 4: Family Groups
        const val TABLE_FAMILY_GROUPS = "family_groups"
        const val COL_GROUP_ID = "id"
        const val COL_GROUP_OWNER_ID = "owner_user_id"
        const val COL_GROUP_NAME = "group_name"
        const val COL_GROUP_CREATED_AT = "created_at"

        // Table 5: Family Members
        const val TABLE_FAMILY_MEMBERS = "family_members"
        const val COL_MEMBER_ID = "id"
        const val COL_MEMBER_GROUP_ID = "group_id"
        const val COL_MEMBER_NAME = "name"
        const val COL_MEMBER_EMAIL = "email"
        const val COL_MEMBER_ROLE = "role"
        const val COL_MEMBER_CREATED_AT = "created_at"
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        // Create Users table
        val createUsersTable = """
            CREATE TABLE $TABLE_USERS (
                $COL_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_USER_FULL_NAME TEXT NOT NULL,
                $COL_USER_EMAIL TEXT UNIQUE NOT NULL,
                $COL_USER_PASSWORD TEXT NOT NULL,
                $COL_USER_CREATED_AT TEXT
            )
        """.trimIndent()
        db.execSQL(createUsersTable)

        // Create Transactions table
        val createTransactionsTable = """
            CREATE TABLE $TABLE_TRANSACTIONS (
                $COL_TRANS_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TRANS_USER_ID INTEGER NOT NULL,
                $COL_TRANS_TITLE TEXT NOT NULL,
                $COL_TRANS_AMOUNT REAL NOT NULL,
                $COL_TRANS_TYPE TEXT NOT NULL,
                $COL_TRANS_CATEGORY TEXT NOT NULL,
                $COL_TRANS_DATE TEXT NOT NULL,
                $COL_TRANS_DESCRIPTION TEXT,
                $COL_TRANS_CREATED_AT TEXT,
                FOREIGN KEY ($COL_TRANS_USER_ID) REFERENCES $TABLE_USERS($COL_USER_ID) ON DELETE CASCADE
            )
        """.trimIndent()
        db.execSQL(createTransactionsTable)

        // Create Savings Goals table
        val createSavingsGoalsTable = """
            CREATE TABLE $TABLE_SAVINGS_GOALS (
                $COL_GOAL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_GOAL_USER_ID INTEGER NOT NULL,
                $COL_GOAL_NAME TEXT NOT NULL,
                $COL_GOAL_TARGET_AMOUNT REAL NOT NULL,
                $COL_GOAL_SAVED_AMOUNT REAL NOT NULL,
                $COL_GOAL_DEADLINE TEXT,
                $COL_GOAL_CREATED_AT TEXT,
                FOREIGN KEY ($COL_GOAL_USER_ID) REFERENCES $TABLE_USERS($COL_USER_ID) ON DELETE CASCADE
            )
        """.trimIndent()
        db.execSQL(createSavingsGoalsTable)

        // Create Family Groups table
        val createFamilyGroupsTable = """
            CREATE TABLE $TABLE_FAMILY_GROUPS (
                $COL_GROUP_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_GROUP_OWNER_ID INTEGER NOT NULL,
                $COL_GROUP_NAME TEXT NOT NULL,
                $COL_GROUP_CREATED_AT TEXT,
                FOREIGN KEY ($COL_GROUP_OWNER_ID) REFERENCES $TABLE_USERS($COL_USER_ID) ON DELETE CASCADE
            )
        """.trimIndent()
        db.execSQL(createFamilyGroupsTable)

        // Create Family Members table
        val createFamilyMembersTable = """
            CREATE TABLE $TABLE_FAMILY_MEMBERS (
                $COL_MEMBER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_MEMBER_GROUP_ID INTEGER NOT NULL,
                $COL_MEMBER_NAME TEXT NOT NULL,
                $COL_MEMBER_EMAIL TEXT,
                $COL_MEMBER_ROLE TEXT,
                $COL_MEMBER_CREATED_AT TEXT,
                FOREIGN KEY ($COL_MEMBER_GROUP_ID) REFERENCES $TABLE_FAMILY_GROUPS($COL_GROUP_ID) ON DELETE CASCADE
            )
        """.trimIndent()
        db.execSQL(createFamilyMembersTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_FAMILY_MEMBERS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_FAMILY_GROUPS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_SAVINGS_GOALS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TRANSACTIONS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }

    private fun getCurrentTimestamp(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        return sdf.format(Date())
    }

    // ==========================================
    // USER METHODS
    // ==========================================

    // Insert user into SQLite
    fun insertUser(user: User): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_USER_FULL_NAME, user.fullName.trim())
            put(COL_USER_EMAIL, user.email.trim().lowercase())
            put(COL_USER_PASSWORD, user.password)
            put(COL_USER_CREATED_AT, if (user.createdAt.isEmpty()) getCurrentTimestamp() else user.createdAt)
        }
        return db.insert(TABLE_USERS, null, values)
    }

    // Retrieve user by email from SQLite
    fun getUserByEmail(email: String): User? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            null,
            "$COL_USER_EMAIL = ?",
            arrayOf(email.trim().lowercase()),
            null,
            null,
            null
        )
        cursor.use {
            if (it.moveToFirst()) {
                return cursorToUser(it)
            }
        }
        return null
    }

    // Validate login against SQLite records
    fun validateLogin(email: String, password: String): User? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            null,
            "$COL_USER_EMAIL = ? AND $COL_USER_PASSWORD = ?",
            arrayOf(email.trim().lowercase(), password),
            null,
            null,
            null
        )
        cursor.use {
            if (it.moveToFirst()) {
                return cursorToUser(it)
            }
        }
        return null
    }

    // Retrieve user by ID
    fun getUserById(userId: Long): User? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            null,
            "$COL_USER_ID = ?",
            arrayOf(userId.toString()),
            null,
            null,
            null
        )
        cursor.use {
            if (it.moveToFirst()) {
                return cursorToUser(it)
            }
        }
        return null
    }

    // Update user profile
    fun updateUserProfile(userId: Long, fullName: String, email: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_USER_FULL_NAME, fullName.trim())
            put(COL_USER_EMAIL, email.trim().lowercase())
        }
        val affected = db.update(TABLE_USERS, values, "$COL_USER_ID = ?", arrayOf(userId.toString()))
        return affected > 0
    }

    // Update user password
    fun updateUserPassword(userId: Long, newPassword: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_USER_PASSWORD, newPassword)
        }
        val affected = db.update(TABLE_USERS, values, "$COL_USER_ID = ?", arrayOf(userId.toString()))
        return affected > 0
    }

    private fun cursorToUser(cursor: Cursor): User {
        return User(
            id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_USER_ID)),
            fullName = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_FULL_NAME)),
            email = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_EMAIL)),
            password = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_PASSWORD)),
            createdAt = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_CREATED_AT)) ?: ""
        )
    }

    // ==========================================
    // TRANSACTION METHODS
    // ==========================================

    // Insert transaction into SQLite
    fun addTransaction(transaction: Transaction): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_TRANS_USER_ID, transaction.userId)
            put(COL_TRANS_TITLE, transaction.title.trim())
            put(COL_TRANS_AMOUNT, transaction.amount)
            put(COL_TRANS_TYPE, transaction.type)
            put(COL_TRANS_CATEGORY, transaction.category)
            put(COL_TRANS_DATE, transaction.date)
            put(COL_TRANS_DESCRIPTION, transaction.description?.trim())
            put(COL_TRANS_CREATED_AT, if (transaction.createdAt.isEmpty()) getCurrentTimestamp() else transaction.createdAt)
        }
        return db.insert(TABLE_TRANSACTIONS, null, values)
    }

    // Retrieve current user's transactions (with optional type filter)
    fun getTransactionsForUser(userId: Long, filterType: String? = null): List<Transaction> {
        val transactions = mutableListOf<Transaction>()
        val db = readableDatabase

        val selection: String
        val selectionArgs: Array<String>
        if (filterType.isNullOrEmpty() || filterType.equals("ALL", ignoreCase = true)) {
            selection = "$COL_TRANS_USER_ID = ?"
            selectionArgs = arrayOf(userId.toString())
        } else {
            selection = "$COL_TRANS_USER_ID = ? AND $COL_TRANS_TYPE = ?"
            selectionArgs = arrayOf(userId.toString(), filterType.uppercase())
        }

        val cursor = db.query(
            TABLE_TRANSACTIONS,
            null,
            selection,
            selectionArgs,
            null,
            null,
            "$COL_TRANS_DATE DESC, $COL_TRANS_ID DESC"
        )
        cursor.use {
            while (it.moveToNext()) {
                transactions.add(cursorToTransaction(it))
            }
        }
        return transactions
    }

    // Retrieve latest N transactions for home dashboard
    fun getRecentTransactionsForUser(userId: Long, limit: Int = 5): List<Transaction> {
        val transactions = mutableListOf<Transaction>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_TRANSACTIONS,
            null,
            "$COL_TRANS_USER_ID = ?",
            arrayOf(userId.toString()),
            null,
            null,
            "$COL_TRANS_DATE DESC, $COL_TRANS_ID DESC",
            limit.toString()
        )
        cursor.use {
            while (it.moveToNext()) {
                transactions.add(cursorToTransaction(it))
            }
        }
        return transactions
    }

    // Retrieve single transaction by ID
    fun getTransactionById(id: Long): Transaction? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_TRANSACTIONS,
            null,
            "$COL_TRANS_ID = ?",
            arrayOf(id.toString()),
            null,
            null,
            null
        )
        cursor.use {
            if (it.moveToFirst()) {
                return cursorToTransaction(it)
            }
        }
        return null
    }

    // Update existing transaction in SQLite
    fun updateTransaction(transaction: Transaction): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_TRANS_TITLE, transaction.title.trim())
            put(COL_TRANS_AMOUNT, transaction.amount)
            put(COL_TRANS_TYPE, transaction.type)
            put(COL_TRANS_CATEGORY, transaction.category)
            put(COL_TRANS_DATE, transaction.date)
            put(COL_TRANS_DESCRIPTION, transaction.description?.trim())
        }
        val affected = db.update(
            TABLE_TRANSACTIONS,
            values,
            "$COL_TRANS_ID = ? AND $COL_TRANS_USER_ID = ?",
            arrayOf(transaction.id.toString(), transaction.userId.toString())
        )
        return affected > 0
    }

    // Delete transaction from SQLite
    fun deleteTransaction(id: Long): Boolean {
        val db = writableDatabase
        val affected = db.delete(TABLE_TRANSACTIONS, "$COL_TRANS_ID = ?", arrayOf(id.toString()))
        return affected > 0
    }

    // Calculate total income from SQLite
    fun getTotalIncome(userId: Long): Double {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT SUM($COL_TRANS_AMOUNT) FROM $TABLE_TRANSACTIONS WHERE $COL_TRANS_USER_ID = ? AND $COL_TRANS_TYPE = 'INCOME'",
            arrayOf(userId.toString())
        )
        var total = 0.0
        cursor.use {
            if (it.moveToFirst() && !it.isNull(0)) {
                total = it.getDouble(0)
            }
        }
        return total
    }

    // Calculate total expenses from SQLite
    fun getTotalExpense(userId: Long): Double {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT SUM($COL_TRANS_AMOUNT) FROM $TABLE_TRANSACTIONS WHERE $COL_TRANS_USER_ID = ? AND $COL_TRANS_TYPE = 'EXPENSE'",
            arrayOf(userId.toString())
        )
        var total = 0.0
        cursor.use {
            if (it.moveToFirst() && !it.isNull(0)) {
                total = it.getDouble(0)
            }
        }
        return total
    }

    // Balance: income - expenses from SQLite
    fun getBalance(userId: Long): Double {
        return getTotalIncome(userId) - getTotalExpense(userId)
    }

    // Category spending totals from SQLite
    fun getCategoryTotals(userId: Long): Map<String, Double> {
        val map = linkedMapOf<String, Double>()
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT $COL_TRANS_CATEGORY, SUM($COL_TRANS_AMOUNT) AS cat_sum FROM $TABLE_TRANSACTIONS WHERE $COL_TRANS_USER_ID = ? AND $COL_TRANS_TYPE = 'EXPENSE' GROUP BY $COL_TRANS_CATEGORY ORDER BY cat_sum DESC",
            arrayOf(userId.toString())
        )
        cursor.use {
            while (it.moveToNext()) {
                val category = it.getString(0)
                val total = it.getDouble(1)
                map[category] = total
            }
        }
        return map
    }

    private fun cursorToTransaction(cursor: Cursor): Transaction {
        return Transaction(
            id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_TRANS_ID)),
            userId = cursor.getLong(cursor.getColumnIndexOrThrow(COL_TRANS_USER_ID)),
            title = cursor.getString(cursor.getColumnIndexOrThrow(COL_TRANS_TITLE)),
            amount = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_TRANS_AMOUNT)),
            type = cursor.getString(cursor.getColumnIndexOrThrow(COL_TRANS_TYPE)),
            category = cursor.getString(cursor.getColumnIndexOrThrow(COL_TRANS_CATEGORY)),
            date = cursor.getString(cursor.getColumnIndexOrThrow(COL_TRANS_DATE)),
            description = cursor.getString(cursor.getColumnIndexOrThrow(COL_TRANS_DESCRIPTION)),
            createdAt = cursor.getString(cursor.getColumnIndexOrThrow(COL_TRANS_CREATED_AT)) ?: ""
        )
    }

    // ==========================================
    // SAVINGS GOALS METHODS
    // ==========================================

    // Insert savings goal into SQLite
    fun addSavingsGoal(goal: SavingsGoal): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_GOAL_USER_ID, goal.userId)
            put(COL_GOAL_NAME, goal.name.trim())
            put(COL_GOAL_TARGET_AMOUNT, goal.targetAmount)
            put(COL_GOAL_SAVED_AMOUNT, goal.savedAmount)
            put(COL_GOAL_DEADLINE, goal.deadline?.trim())
            put(COL_GOAL_CREATED_AT, if (goal.createdAt.isEmpty()) getCurrentTimestamp() else goal.createdAt)
        }
        return db.insert(TABLE_SAVINGS_GOALS, null, values)
    }

    // Retrieve savings goals for user
    fun getSavingsGoals(userId: Long): List<SavingsGoal> {
        val goals = mutableListOf<SavingsGoal>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_SAVINGS_GOALS,
            null,
            "$COL_GOAL_USER_ID = ?",
            arrayOf(userId.toString()),
            null,
            null,
            "$COL_GOAL_ID DESC"
        )
        cursor.use {
            while (it.moveToNext()) {
                goals.add(cursorToSavingsGoal(it))
            }
        }
        return goals
    }

    // Retrieve single goal by ID
    fun getSavingsGoalById(id: Long): SavingsGoal? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_SAVINGS_GOALS,
            null,
            "$COL_GOAL_ID = ?",
            arrayOf(id.toString()),
            null,
            null,
            null
        )
        cursor.use {
            if (it.moveToFirst()) {
                return cursorToSavingsGoal(it)
            }
        }
        return null
    }

    // Edit only goal details. The caller may have loaded the goal before a deposit.
    fun updateSavingsGoal(goal: SavingsGoal): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_GOAL_NAME, goal.name.trim())
            put(COL_GOAL_TARGET_AMOUNT, goal.targetAmount)
            put(COL_GOAL_DEADLINE, goal.deadline?.trim())
        }
        val affected = db.update(
            TABLE_SAVINGS_GOALS,
            values,
            "$COL_GOAL_ID = ? AND $COL_GOAL_USER_ID = ?",
            arrayOf(goal.id.toString(), goal.userId.toString())
        )
        return affected > 0
    }

    // Delete savings goal
    fun deleteSavingsGoal(id: Long): Boolean {
        val db = writableDatabase
        val affected = db.delete(TABLE_SAVINGS_GOALS, "$COL_GOAL_ID = ?", arrayOf(id.toString()))
        return affected > 0
    }

    // Add money to savings goal: saved_amount = saved_amount + amount
    fun addSavingsAmount(goalId: Long, amount: Double): Boolean {
        if (amount <= 0) return false
        val goal = getSavingsGoalById(goalId) ?: return false
        val newAmount = goal.savedAmount + amount
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_GOAL_SAVED_AMOUNT, newAmount)
        }
        val affected = db.update(TABLE_SAVINGS_GOALS, values, "$COL_GOAL_ID = ?", arrayOf(goalId.toString()))
        return affected > 0
    }

    private fun cursorToSavingsGoal(cursor: Cursor): SavingsGoal {
        return SavingsGoal(
            id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_GOAL_ID)),
            userId = cursor.getLong(cursor.getColumnIndexOrThrow(COL_GOAL_USER_ID)),
            name = cursor.getString(cursor.getColumnIndexOrThrow(COL_GOAL_NAME)),
            targetAmount = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_GOAL_TARGET_AMOUNT)),
            savedAmount = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_GOAL_SAVED_AMOUNT)),
            deadline = cursor.getString(cursor.getColumnIndexOrThrow(COL_GOAL_DEADLINE)),
            createdAt = cursor.getString(cursor.getColumnIndexOrThrow(COL_GOAL_CREATED_AT)) ?: ""
        )
    }

    // ==========================================
    // FAMILY GROUP & MEMBER METHODS
    // ==========================================

    // Create family group in SQLite
    fun createFamilyGroup(group: FamilyGroup): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_GROUP_OWNER_ID, group.ownerUserId)
            put(COL_GROUP_NAME, group.groupName.trim())
            put(COL_GROUP_CREATED_AT, if (group.createdAt.isEmpty()) getCurrentTimestamp() else group.createdAt)
        }
        return db.insert(TABLE_FAMILY_GROUPS, null, values)
    }

    // Retrieve family group for owner user
    fun getFamilyGroup(ownerUserId: Long): FamilyGroup? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_FAMILY_GROUPS,
            null,
            "$COL_GROUP_OWNER_ID = ?",
            arrayOf(ownerUserId.toString()),
            null,
            null,
            null
        )
        cursor.use {
            if (it.moveToFirst()) {
                return FamilyGroup(
                    id = it.getLong(it.getColumnIndexOrThrow(COL_GROUP_ID)),
                    ownerUserId = it.getLong(it.getColumnIndexOrThrow(COL_GROUP_OWNER_ID)),
                    groupName = it.getString(it.getColumnIndexOrThrow(COL_GROUP_NAME)),
                    createdAt = it.getString(it.getColumnIndexOrThrow(COL_GROUP_CREATED_AT)) ?: ""
                )
            }
        }
        return null
    }

    // Add family member into SQLite
    fun addFamilyMember(member: FamilyMember): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_MEMBER_GROUP_ID, member.groupId)
            put(COL_MEMBER_NAME, member.name.trim())
            put(COL_MEMBER_EMAIL, member.email?.trim())
            put(COL_MEMBER_ROLE, member.role)
            put(COL_MEMBER_CREATED_AT, if (member.createdAt.isEmpty()) getCurrentTimestamp() else member.createdAt)
        }
        return db.insert(TABLE_FAMILY_MEMBERS, null, values)
    }

    // Retrieve all family members for a group
    fun getFamilyMembers(groupId: Long): List<FamilyMember> {
        val members = mutableListOf<FamilyMember>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_FAMILY_MEMBERS,
            null,
            "$COL_MEMBER_GROUP_ID = ?",
            arrayOf(groupId.toString()),
            null,
            null,
            "$COL_MEMBER_ID ASC"
        )
        cursor.use {
            while (it.moveToNext()) {
                members.add(
                    FamilyMember(
                        id = it.getLong(it.getColumnIndexOrThrow(COL_MEMBER_ID)),
                        groupId = it.getLong(it.getColumnIndexOrThrow(COL_MEMBER_GROUP_ID)),
                        name = it.getString(it.getColumnIndexOrThrow(COL_MEMBER_NAME)),
                        email = it.getString(it.getColumnIndexOrThrow(COL_MEMBER_EMAIL)),
                        role = it.getString(it.getColumnIndexOrThrow(COL_MEMBER_ROLE)),
                        createdAt = it.getString(it.getColumnIndexOrThrow(COL_MEMBER_CREATED_AT)) ?: ""
                    )
                )
            }
        }
        return members
    }

    // Delete family member from SQLite
    fun deleteFamilyMember(memberId: Long): Boolean {
        val db = writableDatabase
        val affected = db.delete(TABLE_FAMILY_MEMBERS, "$COL_MEMBER_ID = ?", arrayOf(memberId.toString()))
        return affected > 0
    }
}
