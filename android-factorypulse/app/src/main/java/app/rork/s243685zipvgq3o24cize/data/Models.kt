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
    val phone: String? = null,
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

/** One entry of the factory's product catalog (Hot Press forms, managed by managers). */
@Serializable
data class Product(
    val id: String? = null,
    @SerialName("factory_id") val factoryId: String? = null,
    val name: String = "",
    val category: String = "Plywood",
    @SerialName("is_demo") val isDemo: Boolean = false,
    @SerialName("client_id") val clientId: String = "",
    @SerialName("created_at") val createdAt: String? = null,
)

/**
 * Factory formulas for Hot Press EOD items (1 ft = 0.305 m):
 * N.A (m2)  = length(m) x width(m) x thickness(mm) x qty / 4
 * Glue line = length(m) x width(m) x thickness(mm) x qty x (plies - 1)
 */
fun naValueCalc(sizeLenFt: Double?, sizeWidFt: Double?, thicknessMm: Int?, qty: Int?): Double? {
    if (sizeLenFt == null || sizeWidFt == null || thicknessMm == null || qty == null) return null
    return sizeLenFt * 0.305 * sizeWidFt * 0.305 * thicknessMm * qty / 4.0
}

fun glueLineCalc(sizeLenFt: Double?, sizeWidFt: Double?, thicknessMm: Int?, qty: Int?, plies: Int?): Double? {
    if (sizeLenFt == null || sizeWidFt == null || thicknessMm == null || qty == null || plies == null || plies < 1) return null
    return sizeLenFt * 0.305 * sizeWidFt * 0.305 * thicknessMm * qty * (plies - 1)
}

/** One decimal, e.g. 2232.6 */
fun fmtCalc(v: Double): String = String.format(java.util.Locale.US, "%.1f", v)

/** One entry of the factory's product category list (managed by managers). */
@Serializable
data class ProductCategory(
    val id: String? = null,
    @SerialName("factory_id") val factoryId: String? = null,
    val name: String = "",
    @SerialName("is_demo") val isDemo: Boolean = false,
    @SerialName("client_id") val clientId: String = "",
    @SerialName("created_at") val createdAt: String? = null,
)

@Serializable
data class Department(
    val id: String,
    @SerialName("factory_id") val factoryId: String? = null,
    val name: String,
    @SerialName("is_demo") val isDemo: Boolean = false,
    /** Fixed sections: `hot_press`, `finishing` or `dispatch`. */
    val section: String = "standard",
) {
    val isHotPress: Boolean get() = section == "hot_press"
    val isFinishing: Boolean get() = section == "finishing"
    val isDispatch: Boolean get() = section == "dispatch"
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
    "resin", "maida", "gm", "fevicol", "melamine", "hardener", "liquor_ammonia", "red_oxide", "sp",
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
    "sp" to "S.P",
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
    val notes: String? = null,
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
    val ply: String? = null,
    @SerialName("in_time") val inTime: String? = null,
    @SerialName("out_time") val outTime: String? = null,
    val pcs: Int = 0,
    @SerialName("rejected_pcs") val rejectedPcs: Int = 0,
    @SerialName("glue_line") val glueLine: String? = null,
    @SerialName("na_value") val naValue: String? = null,
    @SerialName("product_name") val productName: String? = null,
    @SerialName("created_by") val createdBy: String? = null,
    @SerialName("is_demo") val isDemo: Boolean = false,
    @SerialName("client_id") val clientId: String = "",
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("auto_generated") val autoGenerated: Boolean = false,
) {
    /** Square feet for this row: pcs x length x width. */
    val sqft: Double?
        get() = if (sizeLength != null && sizeWidth != null) sizeLength * sizeWidth * pcs else null
}

/** One pull from Hot Press stock into a Finishing shift, plus its two check reports. */
@Serializable
data class FinishingBatch(
    val id: String,
    @SerialName("factory_id") val factoryId: String? = null,
    @SerialName("entry_id") val entryId: String,
    @SerialName("source_item_id") val sourceItemId: String? = null,
    @SerialName("product_name") val productName: String = "",
    @SerialName("thickness_mm") val thicknessMm: Int? = null,
    @SerialName("size_length") val sizeLength: Double? = null,
    @SerialName("size_width") val sizeWidth: Double? = null,
    @SerialName("production_date") val productionDate: String? = null,
    @SerialName("qty_pulled") val qtyPulled: Int = 0,
    // First checking report
    @SerialName("bocket_pcs") val bocketPcs: Int? = null,
    @SerialName("check_thickness") val checkThickness: String? = null,
    @SerialName("pending_process") val pendingProcess: Int? = null,
    // Final checking report
    @SerialName("ready_dispatch") val readyDispatch: Int? = null,
    @SerialName("repairing_b") val repairingB: Int? = null,
    /** Lot number Finishing assigns to this batch; Dispatch ships against it. */
    @SerialName("lot_no") val lotNo: String? = null,
    val notes: String? = null,
    /** `pending` when this batch was pulled from an earlier shift's pending-for-process pcs. */
    @SerialName("pull_source") val pullSource: String? = null,
    @SerialName("created_by") val createdBy: String? = null,
    @SerialName("is_demo") val isDemo: Boolean = false,
    @SerialName("client_id") val clientId: String = "",
    @SerialName("created_at") val createdAt: String? = null,
)

/** Available Hot Press stock for one product / thickness / size / production date. */
data class StockLine(
    val productName: String,
    val thicknessMm: Int?,
    val sizeLength: Double?,
    val sizeWidth: Double?,
    val productionDate: String,
    val produced: Int,
    val pulled: Int,
    /** True when the line offers pcs still waiting for processing in an earlier shift. */
    val fromPending: Boolean = false,
) {
    val available: Int get() = (produced - pulled).coerceAtLeast(0)
}

/** One dispatch recorded by the Dispatch department against a finishing lot. */
@Serializable
data class Dispatch(
    val id: String,
    @SerialName("factory_id") val factoryId: String? = null,
    @SerialName("entry_id") val entryId: String,
    @SerialName("lot_no") val lotNo: String = "",
    @SerialName("product_name") val productName: String = "",
    @SerialName("thickness_mm") val thicknessMm: Int? = null,
    @SerialName("size_length") val sizeLength: Double? = null,
    @SerialName("size_width") val sizeWidth: Double? = null,
    val qty: Int = 0,
    val consignee: String? = null,
    @SerialName("vehicle_no") val vehicleNo: String? = null,
    @SerialName("created_by") val createdBy: String? = null,
    @SerialName("is_demo") val isDemo: Boolean = false,
    @SerialName("client_id") val clientId: String = "",
    @SerialName("created_at") val createdAt: String? = null,
)

/** Dispatched totals for one product / thickness / size. */
data class DispatchLine(
    val productName: String,
    val thicknessMm: Int?,
    val sizeLength: Double?,
    val sizeWidth: Double?,
    val qty: Int,
)

/** Pieces waiting for processing, for one product / thickness / size. */
data class ProcessLine(
    val productName: String,
    val thicknessMm: Int?,
    val sizeLength: Double?,
    val sizeWidth: Double?,
    val pending: Int,
)

/** Ready finished goods totals for one product / thickness / size. */
data class FinalStockLine(
    val productName: String,
    val thicknessMm: Int?,
    val sizeLength: Double?,
    val sizeWidth: Double?,
    /** Ready minus already dispatched. */
    val ready: Int,
    val repairingB: Int,
    val dispatched: Int = 0,
)
