package com.sreelakshmims.myspend.data.local

import androidx.room.TypeConverter
import com.sreelakshmims.myspend.domain.model.DebtStatus
import com.sreelakshmims.myspend.domain.model.DebtType
import com.sreelakshmims.myspend.domain.model.NecessityLevel

class Converters {
    @TypeConverter
    fun fromNecessityLevel(level: NecessityLevel?): String {
        return level?.name ?: NecessityLevel.NECESSITY.name
    }

    @TypeConverter
    fun toNecessityLevel(value: String?): NecessityLevel {
        return try {
            if (value != null) NecessityLevel.valueOf(value) else NecessityLevel.NECESSITY
        } catch (e: Exception) {
            NecessityLevel.NECESSITY
        }
    }

    @TypeConverter
    fun fromDebtType(type: DebtType?): String {
        return type?.name ?: DebtType.LENT.name
    }

    @TypeConverter
    fun toDebtType(value: String?): DebtType {
        return try {
            if (value != null) DebtType.valueOf(value) else DebtType.LENT
        } catch (e: Exception) {
            DebtType.LENT
        }
    }

    @TypeConverter
    fun fromDebtStatus(status: DebtStatus?): String {
        return status?.name ?: DebtStatus.ACTIVE.name
    }

    @TypeConverter
    fun toDebtStatus(value: String?): DebtStatus {
        return try {
            if (value != null) DebtStatus.valueOf(value) else DebtStatus.ACTIVE
        } catch (e: Exception) {
            DebtStatus.ACTIVE
        }
    }
}
