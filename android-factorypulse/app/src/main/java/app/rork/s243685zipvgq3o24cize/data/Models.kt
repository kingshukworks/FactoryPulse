package app.rork.s243685zipvgq3o24cize.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Profile(
    val id: String,
    @SerialName("full_name") val fullName: String = "",
    val role: String = "supervisor",
    @SerialName("factory_id") val factoryId: String = "",
    @SerialName("department_id") val departmentId: String? = null,
) {
    val isOwner: Boolean get() = role == "owner"
    val isManager: Boolean get() = role == "owner" || role == "admin"
}

@Serializable
data class Factory(
    val id: String,
    val name: String = "",
    val code: String? = null,
)

@Serializable
data class Department(
    val id: String,
    @SerialName("factory_id") val factoryId: String? = null,
    val name: String,
    @SerialName("is_demo") val isDemo: Boolean = false,
    /** `standard` or `hot_press` — Hot Press sections log plywood press data. */
    val section: String = "standard",
) {
    val isHotPress: Boolean get() = section == "hot_press"
}

@Serializable
data class ProductionEntry(
    val id: String? = null,
    @SerialName("factory_id") val factoryId: String? = null,
    @SerialName("created_by") val createdBy: String? = null,
    @SerialName("department_id") val departmentId: String,
    @SerialName("entry_date") val entryDate: String,
    @SerialName("lot_number") val lotNumber: String = "",
    @SerialName("target_qty") val targetQty: Int = 0,
    @SerialName("produced_qty") val producedQty: Int = 0,
    @SerialName("rejected_qty") val rejectedQty: Int = 0,
    @SerialName("downtime_minutes") val downtimeMinutes: Int = 0,
    @SerialName("pending_qty") val pendingQty: Int = 0,
    val notes: String? = null,
    val status: String = "open",
    @SerialName("finalized_at") val finalizedAt: String? = null,
    @SerialName("is_demo") val isDemo: Boolean = false,
    @SerialName("client_id") val clientId: String = "",
    @SerialName("created_at") val createdAt: String? = null,
    /** Hot Press end-of-shift chart: consumable key to quantity, e.g. {"resin": "12 kg"}. */
    val consumables: Map<String, String> = emptyMap(),
) {
    val isOpen: Boolean get() = status != "finalized"
    val goodQty: Int get() = (producedQty - rejectedQty).coerceAtLeast(0)
    val efficiency: Int get() =
        if (targetQty > 0) ((producedQty.toFloat() / targetQty) * 100f).toInt() else 0
}

/** Hot Press chart items, in sheet order. Keys are stored in `consumables`. */
val CONSUMABLE_KEYS = listOf(
    "resin", "maida", "gm", "fevicol", "melamine", "hardener", "liquor_ammonia", "red_oxide",
)
val CONSUMABLE_ENGLISH = mapOf(
    "resin" to "Resin Consume",
    "maida" to "Maida Consume",
    "gm" to "GM",
    "fevicol" to "Fevicol",
    "melamine" to "Melamine",
    "hardener" to "Hardener",
    "liquor_ammonia" to "Liquor Ammonia",
    "red_oxide" to "Red Oxide",
)

/** One finished batch logged into an open entry. Good + rejected = total. */
@Serializable
data class Lot(
    val id: String,
    @SerialName("factory_id") val factoryId: String? = null,
    @SerialName("entry_id") val entryId: String,
    @SerialName("lot_number") val lotNumber: String = "",
    @SerialName("total_qty") val totalQty: Int = 0,
    @SerialName("good_qty") val goodQty: Int = 0,
    @SerialName("rejected_qty") val rejectedQty: Int = 0,
    @SerialName("rejection_reason") val rejectionReason: String? = null,
    // Hot Press (plywood) press details per lot.
    @SerialName("size_length") val sizeLength: Double? = null,
    @SerialName("size_width") val sizeWidth: Double? = null,
    @SerialName("thickness_mm") val thicknessMm: Int? = null,
    val ply: String? = null,
    val pressure: String? = null,
    val temperature: String? = null,
    @SerialName("in_time") val inTime: String? = null,
    @SerialName("out_time") val outTime: String? = null,
    @SerialName("product_name") val productName: String? = null,
    @SerialName("glue_line") val glueLine: String? = null,
    @SerialName("na_value") val naValue: String? = null,
    @SerialName("created_by") val createdBy: String? = null,
    @SerialName("is_demo") val isDemo: Boolean = false,
    @SerialName("client_id") val clientId: String = "",
    @SerialName("created_at") val createdAt: String? = null,
) {
    /** Square feet for this lot: pcs × length × width. */
    val sqft: Double?
        get() = if (sizeLength != null && sizeWidth != null) sizeLength * sizeWidth * totalQty else null
}

/** One end-of-day production sheet line for Hot Press: size, pcs, sqft, glue line, N.A, product. */
@Serializable
data class ProductionItem(
    val id: String,
    @SerialName("factory_id") val factoryId: String? = null,
    @SerialName("entry_id") val entryId: String,
    @SerialName("size_length") val sizeLength: Double? = null,
    @SerialName("size_width") val sizeWidth: Double? = null,
    @SerialName("thickness_mm") val thicknessMm: Int? = null,
    val pcs: Int = 0,
    @SerialName("rejected_pcs") val rejectedPcs: Int = 0,
    @SerialName("glue_line") val glueLine: String? = null,
    @SerialName("na_value") val naValue: String? = null,
    @SerialName("product_name") val productName: String? = null,
    @SerialName("created_by") val createdBy: String? = null,
    @SerialName("is_demo") val isDemo: Boolean = false,
    @SerialName("client_id") val clientId: String = "",
    @SerialName("created_at") val createdAt: String? = null,
) {
    /** Square feet for this row: pcs x length x width. */
    val sqft: Double?
        get() = if (sizeLength != null && sizeWidth != null) sizeLength * sizeWidth * pcs else null
}
