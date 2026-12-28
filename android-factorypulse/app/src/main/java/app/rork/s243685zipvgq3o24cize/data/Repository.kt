package app.rork.s243685zipvgq3o24cize.data

import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.put
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt
import kotlin.random.Random

private val repoJson = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
    encodeDefaults = false
}

private fun JsonObject.stringAt(key: String): String? =
    this[key]?.jsonPrimitive?.contentOrNull

private fun JsonObject.authToken(): String? = stringAt("access_token")

fun newId(): String = java.util.UUID.randomUUID().toString()

/** Explicit payloads so zero values (pending 0, produced 0, …) always reach the server. */
private fun entryPayload(e: ProductionEntry): JsonObject = buildJsonObject {
    put("id", e.id)
    put("factory_id", e.factoryId)
    put("created_by", e.createdBy)
    put("department_id", e.departmentId)
    put("entry_date", e.entryDate)
    put("lot_number", e.lotNumber)
    put("target_qty", e.targetQty)
    put("produced_qty", e.producedQty)
    put("rejected_qty", e.rejectedQty)
    put("downtime_minutes", e.downtimeMinutes)
    put("pending_qty", e.pendingQty)
    put("status", e.status)
    put("finalized_at", e.finalizedAt)
    put("notes", e.notes)
    put("is_demo", e.isDemo)
    put("client_id", e.clientId)
    put("consumables", buildJsonObject { e.consumables.forEach { (k, v) -> put(k, v) } })
}

private fun lotPayload(l: Lot): JsonObject = buildJsonObject {
    put("id", l.id)
    put("factory_id", l.factoryId)
    put("entry_id", l.entryId)
    put("lot_number", l.lotNumber)
    put("total_qty", l.totalQty)
    put("good_qty", l.goodQty)
    put("rejected_qty", l.rejectedQty)
    put("rejection_reason", l.rejectionReason)
    put("size_length", l.sizeLength)
    put("size_width", l.sizeWidth)
    put("thickness_mm", l.thicknessMm)
    put("ply", l.ply)
    put("pressure", l.pressure)
    put("temperature", l.temperature)
    put("in_time", l.inTime)
    put("out_time", l.outTime)
    put("product_name", l.productName)
    put("glue_line", l.glueLine)
    put("na_value", l.naValue)
    put("notes", l.notes)
    put("created_by", l.createdBy)
    put("is_demo", l.isDemo)
    put("client_id", l.clientId)
}

private fun batchPayload(b: FinishingBatch): JsonObject = buildJsonObject {
    put("id", b.id)
    put("factory_id", b.factoryId)
    put("entry_id", b.entryId)
    put("source_item_id", b.sourceItemId)
    put("product_name", b.productName)
    put("thickness_mm", b.thicknessMm)
    put("size_length", b.sizeLength)
    put("size_width", b.sizeWidth)
    put("production_date", b.productionDate)
    put("qty_pulled", b.qtyPulled)
    put("bocket_pcs", b.bocketPcs)
    put("check_thickness", b.checkThickness)
    put("pending_process", b.pendingProcess)
    put("ready_dispatch", b.readyDispatch)
    put("repairing_b", b.repairingB)
    put("lot_no", b.lotNo)
    put("notes", b.notes)
    put("pull_source", b.pullSource)
    put("created_by", b.createdBy)
    put("is_demo", b.isDemo)
    put("client_id", b.clientId)
}

private fun dispatchPayload(d: Dispatch): JsonObject = buildJsonObject {
    put("id", d.id)
    put("factory_id", d.factoryId)
    put("entry_id", d.entryId)
    put("lot_no", d.lotNo)
    put("product_name", d.productName)
    put("thickness_mm", d.thicknessMm)
    put("size_length", d.sizeLength)
    put("size_width", d.sizeWidth)
    put("qty", d.qty)
    put("consignee", d.consignee)
    put("vehicle_no", d.vehicleNo)
    put("created_by", d.createdBy)
    put("is_demo", d.isDemo)
    put("client_id", d.clientId)
}

private fun itemPayload(i: ProductionItem): JsonObject = buildJsonObject {
    put("id", i.id)
    put("factory_id", i.factoryId)
    put("entry_id", i.entryId)
    put("size_length", i.sizeLength)
    put("size_width", i.sizeWidth)
    put("thickness_mm", i.thicknessMm)
    put("ply", i.ply)
    put("in_time", i.inTime)
    put("out_time", i.outTime)
    put("pcs", i.pcs)
    put("rejected_pcs", i.rejectedPcs)
    put("glue_line", i.glueLine)
    put("na_value", i.naValue)
    put("product_name", i.productName)
    put("created_by", i.createdBy)
    put("is_demo", i.isDemo)
    put("client_id", i.clientId)
}


/** True when the user typed a mobile number instead of an email address. */
fun isPhoneInput(raw: String): Boolean {
    val t = raw.trim()
    if (t.contains('@')) return false
    val digits = t.filter { it.isDigit() }
    return digits.length in 10..13
}

/** The 10-digit number a phone user signs in with (ignores +91 / spaces). */
fun phoneDigits(raw: String): String {
    val digits = raw.filter { it.isDigit() }
    return if (digits.length > 10) digits.takeLast(10) else digits
}

/** Hidden address the number maps to for sign-in -- never shown to the user. */
fun phoneEmail(digits: String): String = "$digits@phone.factorypulse.app"

class Repository(private val store: LocalStore, private val api: SupabaseApi) {

    var data: LocalData = store.load()
        private set

    private fun persist() = store.save(data)

    private fun set(newData: LocalData) {
        data = newData
        persist()
    }

    // ---- Session ----

    fun restoreSession(): Session? = data.session

    fun signOut() = set(
        data.copy(
            session = null,
            profile = null,
            factory = null,
            departments = emptyList(),
            entries = emptyList(),
            lots = emptyList(),
            items = emptyList(),
            batches = emptyList(),
            pending = emptyList(),
            pendingLots = emptyList(),
            pendingLotDeletes = emptyList(),
            pendingItems = emptyList(),
            pendingBatches = emptyList(),
            pendingBatchDeletes = emptyList(),
            dispatches = emptyList(),
            pendingDispatches = emptyList(),
            pendingDispatchDeletes = emptyList(),
            pendingItemDeletes = emptyList(),
            pendingEntryDeletes = emptyList(),
            pendingProfileDeletes = emptyList(),
            products = emptyList(),
            pendingProducts = emptyList(),
            pendingProductDeletes = emptyList(),
            team = emptyList(),
        )
    )

    fun updateLanguage(lang: String) = set(data.copy(language = lang))

    // ---- Auth ----

    suspend fun signIn(email: String, password: String) {
        val resp = api.signIn(email.trim(), password)
        val token = resp.authToken()
            ?: throw ApiError(resp.stringAt("msg") ?: resp.stringAt("error_description") ?: "Sign-in failed")
        val session = Session(
            accessToken = token,
            refreshToken = resp.stringAt("refresh_token") ?: "",
            userId = resp["user"]?.jsonObject?.get("id")?.jsonPrimitive?.content ?: "",
            email = email.trim(),
        )
        set(data.copy(session = session))
        loadAll()
    }

    suspend fun signUp(
        fullName: String,
        role: String,
        factoryName: String?,
        factoryCode: String?,
        email: String,
        password: String,
        phone: String? = null,
    ) {
        val resp = api.signUp(email.trim(), password)
        var token = resp.authToken()
        val retry: JsonObject?
        if (token == null) {
            // Account created but no session returned (e.g. confirmation pending):
            // try a normal sign-in so the user gets a precise error if blocked.
            retry = api.signIn(email.trim(), password)
            token = retry.authToken()
                ?: throw ApiError(retry.stringAt("msg") ?: "Check your email to confirm the account, then sign in.")
        } else {
            retry = null
        }
        val session = Session(
            accessToken = token,
            refreshToken = resp.stringAt("refresh_token") ?: retryTokenFallback(email, password),
            userId = resp["user"]?.jsonObject?.get("id")?.jsonPrimitive?.content ?: "",
            email = email.trim(),
        )
        set(data.copy(session = session))

        withAuth {
            api.rpc(
                "signup_profile",
                buildJsonObject {
                    put("p_full_name", fullName.trim())
                    put("p_role", role)
                    put("p_factory_name", factoryName?.trim()?.takeIf { it.isNotEmpty() })
                    put("p_factory_code", factoryCode?.trim()?.uppercase()?.takeIf { it.isNotEmpty() })
                    put("p_phone", phone)
                },
                it
            ).jsonPrimitive.content
        }
        loadAll()
    }

    /** Owner sets a member's password directly (no email involved). */
    suspend fun setMemberPassword(memberId: String, newPassword: String) {
        withAuth { token ->
            api.rpc(
                "set_member_password",
                buildJsonObject {
                    put("target", memberId)
                    put("new_password", newPassword)
                },
                token,
            )
        }
    }

    // ---- Password reset (email code) ----

    suspend fun sendResetCode(email: String) {
        api.sendOtp(email)
    }

    /** Verifies the emailed code, sets the new password and signs the user in. */
    suspend fun verifyResetCode(email: String, code: String, newPassword: String) {
        val resp = api.verifyOtp(email, code)
        val token = resp.authToken()
            ?: throw ApiError(
                resp.stringAt("msg") ?: resp.stringAt("error_description")
                    ?: resp.stringAt("error") ?: "Invalid or expired code"
            )
        api.updateUserPassword(token, newPassword)
        val session = Session(
            accessToken = token,
            refreshToken = resp.stringAt("refresh_token") ?: "",
            userId = resp["user"]?.jsonObject?.get("id")?.jsonPrimitive?.content ?: "",
            email = email.trim(),
        )
        set(data.copy(session = session))
        loadAll()
    }

    private suspend fun retryTokenFallback(email: String, password: String): String {
        return try {
            api.signIn(email, password).stringAt("refresh_token") ?: ""
        } catch (_: Exception) {
            ""
        }
    }

    private suspend fun <T> withAuth(block: suspend (String) -> T): T {
        val session = data.session ?: throw ApiError("Not signed in")
        try {
            return block(session.accessToken)
        } catch (e: ApiError) {
            val msg = e.message ?: ""
            val expired = msg.contains("JWT", ignoreCase = true) || msg.contains("401") ||
                msg.contains("expired", ignoreCase = true) || msg.contains("invalid_grant", ignoreCase = true)
            if (!expired || session.refreshToken.isEmpty()) throw e
            val refreshed = try {
                api.refreshSession(session.refreshToken)
            } catch (_: Exception) {
                throw e
            }
            val newToken = refreshed.authToken() ?: throw e
            set(
                data.copy(
                    session = session.copy(
                        accessToken = newToken,
                        refreshToken = refreshed.stringAt("refresh_token") ?: session.refreshToken,
                    )
                )
            )
            return block(newToken)
        }
    }

    // ---- Loading & sync ----

    suspend fun loadAll() = coroutineScope {
        val session = data.session ?: return@coroutineScope
        withAuth { token ->
            syncPendingEntries(token)
            syncLotDeletes(token)
            syncPendingLots(token)
            syncItemDeletes(token)
            syncPendingItems(token)
            syncBatchDeletes(token)
            syncPendingBatches(token)
            syncDispatchDeletes(token)
            syncPendingProducts(token)
            syncProductDeletes(token)
            syncPendingDispatches(token)
            syncEntryDeletes(token)
            syncProfileDeletes(token)

            val profile = api.select("profiles", "select=*&id=eq.${session.userId}", token)
                .firstOrNull()
                ?.let { repoJson.decodeFromJsonElement(Profile.serializer(), it.jsonObject) }
                ?: return@withAuth

            // Fetch everything in parallel — the slow part of every sync.
            val factoryD = async {
                api.select("factories", "select=*&id=eq.${profile.factoryId}", token)
                    .firstOrNull()
                    ?.let { repoJson.decodeFromJsonElement(Factory.serializer(), it.jsonObject) }
            }
            val deptsD = async {
                api.select(
                    "departments", "select=*&order=name.asc&factory_id=eq.${profile.factoryId}", token
                ).map { repoJson.decodeFromJsonElement(Department.serializer(), it.jsonObject) }
            }
            val entriesD = async {
                api.select(
                    "production_entries",
                    "select=*&order=created_at.desc&limit=2000&factory_id=eq.${profile.factoryId}",
                    token
                ).map { repoJson.decodeFromJsonElement(ProductionEntry.serializer(), it.jsonObject) }
            }
            val lotsD = async {
                api.select(
                    "lots",
                    "select=*&order=created_at.asc&limit=5000&factory_id=eq.${profile.factoryId}",
                    token
                ).map { repoJson.decodeFromJsonElement(Lot.serializer(), it.jsonObject) }
            }
            val itemsD = async {
                api.select(
                    "production_items",
                    "select=*&order=created_at.asc&limit=5000&factory_id=eq.${profile.factoryId}",
                    token
                ).map { repoJson.decodeFromJsonElement(ProductionItem.serializer(), it.jsonObject) }
            }
            val batchesD = async {
                api.select(
                    "finishing_batches",
                    "select=*&order=created_at.asc&limit=5000&factory_id=eq.${profile.factoryId}",
                    token
                ).map { repoJson.decodeFromJsonElement(FinishingBatch.serializer(), it.jsonObject) }
            }
            val dispatchesD = async {
                api.select(
                    "dispatches",
                    "select=*&order=created_at.asc&limit=5000&factory_id=eq.${profile.factoryId}",
                    token
                ).map { repoJson.decodeFromJsonElement(Dispatch.serializer(), it.jsonObject) }
            }
            val productsD = async {
            api.select(
                "products",
                "select=*&factory_id=eq.${profile.factoryId}&order=name.asc",
                token
            ).map { repoJson.decodeFromJsonElement(Product.serializer(), it.jsonObject) }
        }
        val teamD = async {
                if (profile.isManager) api.select(
                    "profiles",
                    "select=*&factory_id=eq.${profile.factoryId}&order=full_name.asc",
                    token
                ).map { repoJson.decodeFromJsonElement(Profile.serializer(), it.jsonObject) }
                else listOf(profile)
            }
            val factory = factoryD.await()
            val serverDepts = deptsD.await()
            val serverEntries = entriesD.await()
            val serverLots = lotsD.await()
            val serverItems = itemsD.await()
            val serverBatches = batchesD.await()
            val serverDispatches = dispatchesD.await()
            var serverProducts = productsD.await()
            if (serverProducts.isEmpty() && profile.isManager) {
                // First sync of a new factory: create the starting catalog.
                try {
                    api.insert(
                        "products",
                        JsonArray(PRODUCT_SEED.map { (name, cat) ->
                            productPayload(
                                Product(clientId = newId(), factoryId = profile.factoryId, name = name, category = cat)
                            )
                        }),
                        token,
                    )
                    serverProducts = api.select(
                        "products", "select=*&factory_id=eq.${profile.factoryId}&order=name.asc", token
                    ).map { repoJson.decodeFromJsonElement(Product.serializer(), it.jsonObject) }
                } catch (_: Exception) {
                }
            }
            val serverTeam = teamD.await()

            set(
                data.copy(
                    profile = profile,
                    factory = factory,
                    team = serverTeam,
                    departments = mergeDepartments(serverDepts, data.departments),
                    entries = mergeEntries(serverEntries, data.entries),
                    lots = mergeLots(serverLots, data.lots),
                    items = mergeItems(serverItems, data.items),
                    batches = mergeBatches(serverBatches, data.batches),
                    dispatches = mergeDispatches(serverDispatches, data.dispatches),
                    products = mergeProducts(serverProducts, data.products),
                )
            )

            if (data.departments.isEmpty() && !data.demoSeeded) {
                seedDemoData(token, profile.factoryId)
            }
        }
    }

    private fun mergeDepartments(server: List<Department>, local: List<Department>): List<Department> {
        val serverIds = server.map { it.id }.toSet()
        return (server + local.filter { it.id !in serverIds }).sortedBy { it.name.lowercase() }
    }

    private fun mergeEntries(server: List<ProductionEntry>, local: List<ProductionEntry>): List<ProductionEntry> {
        val serverClientIds = server.map { it.clientId }.toSet()
        // A local row survives a merge only while it is still queued for upload:
        // once synced, the server copy is the source of truth, so a row that was
        // deleted on another device disappears here too instead of coming back.
        val pendingIds = data.pending.map { it.clientId }.toSet()
        val localOnly = local.filter { it.clientId !in serverClientIds && it.clientId in pendingIds }
        return (localOnly + server).sortedWith(
            compareByDescending<ProductionEntry> { it.entryDate }.thenByDescending { it.createdAt ?: "" }
        )
    }

    private fun mergeLots(server: List<Lot>, local: List<Lot>): List<Lot> {
        val serverClientIds = server.map { it.clientId }.toSet()
        val pendingIds = data.pendingLots.map { it.clientId }.toSet()
        val localOnly = local.filter { it.clientId !in serverClientIds && it.clientId in pendingIds && it.clientId !in data.pendingLotDeletes }
        return (localOnly + server).sortedWith(compareBy<Lot> { it.createdAt ?: "9999" }.thenBy { it.clientId })
    }

    private fun mergeBatches(server: List<FinishingBatch>, local: List<FinishingBatch>): List<FinishingBatch> {
        val serverClientIds = server.map { it.clientId }.toSet()
        val pendingIds = data.pendingBatches.map { it.clientId }.toSet()
        val localOnly = local.filter { it.clientId !in serverClientIds && it.clientId in pendingIds && it.clientId !in data.pendingBatchDeletes }
        return (localOnly + server).sortedWith(compareBy<FinishingBatch> { it.createdAt ?: "9999" }.thenBy { it.clientId })
    }

/** The factory's starting product catalog, seeded once per factory. */
private val PRODUCT_SEED = listOf(
    "MR Okomo" to "Plywood",
    "SMR Okomo" to "Plywood",
    "MR Gurjan" to "Plywood",
    "SMR Gurjan" to "Plywood",
    "MR BB" to "Blockboard",
    "TMR BB" to "Blockboard",
    "Pine BB" to "Blockboard",
)

private fun productPayload(p: Product): JsonObject = buildJsonObject {
    put("id", p.id)
    put("factory_id", p.factoryId)
    put("name", p.name)
    put("category", p.category)
    put("is_demo", p.isDemo)
    put("client_id", p.clientId)
}

private fun mergeProducts(server: List<Product>, local: List<Product>): List<Product> {
    val serverClientIds = server.map { it.clientId }.toSet()
    val pendingIds = data.pendingProducts.map { it.clientId }.toSet()
    val localOnly = local.filter { it.clientId !in serverClientIds && it.clientId in pendingIds && it.clientId !in data.pendingProductDeletes }
    return (localOnly + server).sortedWith(
        compareBy<Product> { it.category.lowercase() }.thenBy { it.name.lowercase() }
    )
}

private suspend fun syncPendingProducts(token: String) {
    val queue = data.pendingProducts
    if (queue.isEmpty()) return
    val remaining = mutableListOf<Product>()
    for (p in queue) {
        try {
            val enriched = p.copy(factoryId = p.factoryId ?: data.profile?.factoryId)
            api.insert("products", JsonArray(listOf(productPayload(enriched))), token)
        } catch (e: ApiError) {
            val msg = e.message ?: ""
            if (msg.contains("duplicate", ignoreCase = true) || msg.contains("client_id", ignoreCase = true)) {
                // Already synced from another device/session — drop it.
            } else {
                remaining.add(p)
            }
        } catch (_: Exception) {
            remaining.add(p)
        }
    }
    if (remaining.size != queue.size) {
        set(data.copy(pendingProducts = remaining))
    }
}

private suspend fun syncProductDeletes(token: String) {
    val ids = data.pendingProductDeletes
    if (ids.isEmpty()) return
    val remaining = mutableListOf<String>()
    for (cid in ids) {
        try {
            api.deleteRows("products", "client_id", cid, token)
        } catch (_: Exception) {
            remaining.add(cid)
        }
    }
    if (remaining.size != ids.size) {
        set(data.copy(pendingProductDeletes = remaining))
    }
}

private fun mergeDispatches(server: List<Dispatch>, local: List<Dispatch>): List<Dispatch> {
        val serverClientIds = server.map { it.clientId }.toSet()
        val pendingIds = data.pendingDispatches.map { it.clientId }.toSet()
        val localOnly = local.filter { it.clientId !in serverClientIds && it.clientId in pendingIds && it.clientId !in data.pendingDispatchDeletes }
        return (localOnly + server).sortedWith(compareBy<Dispatch> { it.createdAt ?: "9999" }.thenBy { it.clientId })
    }

    private suspend fun syncPendingDispatches(token: String) {
        val queue = data.pendingDispatches
        if (queue.isEmpty()) return
        val remaining = mutableListOf<Dispatch>()
        for (d in queue) {
            try {
                val enriched = d.copy(
                    factoryId = d.factoryId ?: data.profile?.factoryId,
                    createdBy = d.createdBy ?: data.session?.userId,
                )
                api.insert("dispatches", JsonArray(listOf(dispatchPayload(enriched))), token)
            } catch (e: ApiError) {
                val msg = e.message ?: ""
                if (msg.contains("duplicate", ignoreCase = true) || msg.contains("client_id", ignoreCase = true)) {
                    // Already synced from another device/session — drop it.
                } else {
                    remaining.add(d)
                }
            } catch (_: Exception) {
                remaining.add(d)
            }
        }
        if (remaining.size != queue.size) {
            set(data.copy(pendingDispatches = remaining))
        }
    }

    private suspend fun syncDispatchDeletes(token: String) {
        val ids = data.pendingDispatchDeletes
        if (ids.isEmpty()) return
        val remaining = mutableListOf<String>()
        for (cid in ids) {
            try {
                api.deleteRows("dispatches", "client_id", cid, token)
            } catch (_: Exception) {
                remaining.add(cid)
            }
        }
        if (remaining.size != ids.size) {
            set(data.copy(pendingDispatchDeletes = remaining))
        }
    }

    private suspend fun syncPendingBatches(token: String) {
        val queue = data.pendingBatches
        if (queue.isEmpty()) return
        val remaining = mutableListOf<FinishingBatch>()
        for (batch in queue) {
            try {
                val enriched = batch.copy(
                    factoryId = batch.factoryId ?: data.profile?.factoryId,
                    createdBy = batch.createdBy ?: data.session?.userId,
                )
                api.insert("finishing_batches", JsonArray(listOf(batchPayload(enriched))), token)
            } catch (e: ApiError) {
                val msg = e.message ?: ""
                if (msg.contains("duplicate", ignoreCase = true) || msg.contains("client_id", ignoreCase = true)) {
                    // Already synced from another device/session — drop it.
                } else {
                    remaining.add(batch)
                }
            } catch (_: Exception) {
                remaining.add(batch)
            }
        }
        if (remaining.size != queue.size) {
            set(data.copy(pendingBatches = remaining))
        }
    }

    private suspend fun syncBatchDeletes(token: String) {
        val ids = data.pendingBatchDeletes
        if (ids.isEmpty()) return
        val remaining = mutableListOf<String>()
        for (cid in ids) {
            try {
                api.deleteRows("finishing_batches", "client_id", cid, token)
            } catch (_: Exception) {
                remaining.add(cid)
            }
        }
        if (remaining.size != ids.size) {
            set(data.copy(pendingBatchDeletes = remaining))
        }
    }

    private fun mergeItems(server: List<ProductionItem>, local: List<ProductionItem>): List<ProductionItem> {
        val serverClientIds = server.map { it.clientId }.toSet()
        val pendingIds = data.pendingItems.map { it.clientId }.toSet()
        val localOnly = local.filter { it.clientId !in serverClientIds && it.clientId in pendingIds && it.clientId !in data.pendingItemDeletes }
        return (localOnly + server).sortedWith(compareBy<ProductionItem> { it.createdAt ?: "9999" }.thenBy { it.clientId })
    }

    private suspend fun syncPendingItems(token: String) {
        val queue = data.pendingItems
        if (queue.isEmpty()) return
        val remaining = mutableListOf<ProductionItem>()
        for (item in queue) {
            try {
                val enriched = item.copy(
                    factoryId = item.factoryId ?: data.profile?.factoryId,
                    createdBy = item.createdBy ?: data.session?.userId,
                )
                api.insert("production_items", JsonArray(listOf(itemPayload(enriched))), token)
            } catch (e: ApiError) {
                val msg = e.message ?: ""
                if (msg.contains("duplicate", ignoreCase = true) || msg.contains("client_id", ignoreCase = true)) {
                    // Already synced from another device/session — drop it.
                } else {
                    remaining.add(item)
                }
            } catch (_: Exception) {
                remaining.add(item)
            }
        }
        if (remaining.size != queue.size) {
            set(data.copy(pendingItems = remaining))
        }
    }

    private suspend fun syncItemDeletes(token: String) {
        val ids = data.pendingItemDeletes
        if (ids.isEmpty()) return
        val remaining = mutableListOf<String>()
        for (cid in ids) {
            try {
                api.deleteRows("production_items", "client_id", cid, token)
            } catch (_: Exception) {
                remaining.add(cid)
            }
        }
        if (remaining.size != ids.size) {
            set(data.copy(pendingItemDeletes = remaining))
        }
    }

    private suspend fun syncPendingEntries(token: String) {
        val queue = data.pending
        if (queue.isEmpty()) return
        val remaining = mutableListOf<ProductionEntry>()
        for (entry in queue) {
            try {
                val enriched = entry.copy(
                    factoryId = entry.factoryId ?: data.profile?.factoryId,
                    createdBy = entry.createdBy ?: data.session?.userId,
                )
                api.insert(
                    "production_entries",
                    JsonArray(listOf(entryPayload(enriched))),
                    token,
                )
            } catch (e: ApiError) {
                val msg = e.message ?: ""
                if (msg.contains("duplicate", ignoreCase = true) || msg.contains("client_id", ignoreCase = true)) {
                    // Already synced from another device/session — drop it.
                } else {
                    remaining.add(entry)
                }
            } catch (_: Exception) {
                remaining.add(entry)
            }
        }
        if (remaining.size != queue.size) {
            set(data.copy(pending = remaining))
        }
    }

    private suspend fun syncPendingLots(token: String) {
        val queue = data.pendingLots
        if (queue.isEmpty()) return
        val remaining = mutableListOf<Lot>()
        for (lot in queue) {
            try {
                val enriched = lot.copy(
                    factoryId = lot.factoryId ?: data.profile?.factoryId,
                    createdBy = lot.createdBy ?: data.session?.userId,
                )
                api.insert("lots", JsonArray(listOf(lotPayload(enriched))), token)
            } catch (e: ApiError) {
                val msg = e.message ?: ""
                if (msg.contains("duplicate", ignoreCase = true) || msg.contains("client_id", ignoreCase = true)) {
                    // Already synced from another device/session — drop it.
                } else {
                    remaining.add(lot)
                }
            } catch (_: Exception) {
                remaining.add(lot)
            }
        }
        if (remaining.size != queue.size) {
            set(data.copy(pendingLots = remaining))
        }
    }

    private suspend fun syncLotDeletes(token: String) {
        val ids = data.pendingLotDeletes
        if (ids.isEmpty()) return
        val remaining = mutableListOf<String>()
        for (cid in ids) {
            try {
                api.deleteRows("lots", "client_id", cid, token)
            } catch (_: Exception) {
                remaining.add(cid)
            }
        }
        if (remaining.size != ids.size) {
            set(data.copy(pendingLotDeletes = remaining))
        }
    }

    suspend fun refresh() = loadAll()

    // ---- Writes ----

    /** Queue the latest local state of an entry; the upsert inserts or updates by client_id. */
    private suspend fun applyEntryUpdate(updated: ProductionEntry) {
        val queue = data.pending.filter { it.clientId != updated.clientId } + updated
        set(
            data.copy(
                entries = data.entries.map { if (it.clientId == updated.clientId) updated else it },
                pending = queue,
            )
        )
        try {
            withAuth { syncPendingEntries(it) }
        } catch (_: Exception) {
            // Offline: stays queued and syncs later.
        }
    }

    private suspend fun applyLotUpdate(lot: Lot) {
        val queue = data.pendingLots.filter { it.clientId != lot.clientId } + lot
        set(
            data.copy(
                lots = data.lots.map { if (it.clientId == lot.clientId) lot else it },
                pendingLots = queue,
            )
        )
        try {
            withAuth { syncPendingLots(it) }
        } catch (_: Exception) {
            // Offline: stays queued and syncs later.
        }
    }

    /** Recompute an entry's totals from its lots: produced = all items, rejected = rejects. */
    private fun recompute(entry: ProductionEntry): ProductionEntry {
        val lots = data.lots.filter { it.entryId == entry.id }
        val produced = lots.sumOf { it.totalQty }
        val rejected = lots.sumOf { it.rejectedQty }
        return entry.copy(
            producedQty = produced,
            rejectedQty = rejected,
            pendingQty = (entry.targetQty - produced).coerceAtLeast(0),
        )
    }

    /** Create a new shift plan for a department: target first, lots logged during the shift. */
    suspend fun saveEntry(
        departmentId: String,
        entryDate: String,
        targetQty: Int,
        downtimeMinutes: Int,
        notes: String?,
    ): ProductionEntry {
        val entry = ProductionEntry(
            id = newId(),
            factoryId = data.profile?.factoryId,
            createdBy = data.session?.userId,
            departmentId = departmentId,
            entryDate = entryDate,
            targetQty = targetQty,
            pendingQty = targetQty.coerceAtLeast(0),
            downtimeMinutes = downtimeMinutes,
            notes = notes?.trim()?.takeIf { it.isNotEmpty() },
            status = "open",
            clientId = newId(),
        )
        set(data.copy(entries = listOf(entry) + data.entries, pending = data.pending + entry))
        try {
            withAuth { syncPendingEntries(it) }
        } catch (_: Exception) {
            // Offline: the entry stays in the local queue and syncs later.
        }
        return entry
    }

    suspend fun updateEntryPlan(entryClientId: String, targetQty: Int, downtimeMinutes: Int, notes: String?) {
        val entry = data.entries.firstOrNull { it.clientId == entryClientId } ?: return
        applyEntryUpdate(
            recompute(
                entry.copy(
                    targetQty = targetQty,
                    downtimeMinutes = downtimeMinutes,
                    notes = notes?.trim()?.takeIf { it.isNotEmpty() },
                )
            )
        )
    }

    /** Save the end-of-shift Hot Press chart onto the entry (rides the entry upsert). */
    suspend fun saveConsumables(entryClientId: String, consumables: Map<String, String>) {
        val entry = data.entries.firstOrNull { it.clientId == entryClientId } ?: return
        applyEntryUpdate(entry.copy(consumables = consumables.filter { it.value.isNotBlank() }))
    }

    suspend fun setEntryFinalized(entryClientId: String, finalized: Boolean) {
        val entry = data.entries.firstOrNull { it.clientId == entryClientId } ?: return
        if ((entry.status == "finalized") == finalized) return
        applyEntryUpdate(
            entry.copy(
                status = if (finalized) "finalized" else "open",
                finalizedAt = if (finalized) OffsetDateTime.now().toString() else null,
            )
        )
    }

    suspend fun addLot(
        entryClientId: String,
        lotNumber: String,
        totalQty: Int,
        rejectedQty: Int,
        rejectionReason: String?,
        sizeLength: Double? = null,
        sizeWidth: Double? = null,
        thicknessMm: Int? = null,
        ply: String? = null,
        pressure: String? = null,
        temperature: String? = null,
        inTime: String? = null,
        outTime: String? = null,
        productName: String? = null,
        glueLine: String? = null,
        naValue: String? = null,
        notes: String? = null,
    ): Boolean {
        val entry = data.entries.firstOrNull { it.clientId == entryClientId } ?: return false
        val entryId = entry.id ?: return false
        if (totalQty <= 0) return false
        val rej = rejectedQty.coerceIn(0, totalQty)
        val lot = Lot(
            id = newId(),
            factoryId = entry.factoryId ?: data.profile?.factoryId,
            entryId = entryId,
            lotNumber = lotNumber.trim(),
            totalQty = totalQty,
            goodQty = totalQty - rej,
            rejectedQty = rej,
            rejectionReason = rejectionReason?.trim()?.takeIf { it.isNotEmpty() },
            sizeLength = sizeLength,
            sizeWidth = sizeWidth,
            thicknessMm = thicknessMm,
            ply = ply?.trim()?.takeIf { it.isNotEmpty() },
            pressure = pressure?.trim()?.takeIf { it.isNotEmpty() },
            temperature = temperature?.trim()?.takeIf { it.isNotEmpty() },
            inTime = inTime?.trim()?.takeIf { it.isNotEmpty() },
            outTime = outTime?.trim()?.takeIf { it.isNotEmpty() },
            productName = productName?.trim()?.takeIf { it.isNotEmpty() },
            glueLine = glueLine?.trim()?.takeIf { it.isNotEmpty() },
            naValue = naValue?.trim()?.takeIf { it.isNotEmpty() },
            notes = notes?.trim()?.takeIf { it.isNotEmpty() },
            createdBy = data.session?.userId,
            clientId = newId(),
        )
        set(data.copy(lots = data.lots + lot))
        applyLotUpdate(lot)
        applyEntryUpdate(recompute(entry))
        return true
    }

    suspend fun updateLot(
        lotClientId: String,
        lotNumber: String,
        totalQty: Int,
        rejectedQty: Int,
        rejectionReason: String?,
        sizeLength: Double? = null,
        sizeWidth: Double? = null,
        thicknessMm: Int? = null,
        ply: String? = null,
        pressure: String? = null,
        temperature: String? = null,
        inTime: String? = null,
        outTime: String? = null,
        productName: String? = null,
        glueLine: String? = null,
        naValue: String? = null,
        notes: String? = null,
    ): Boolean {
        val lot = data.lots.firstOrNull { it.clientId == lotClientId } ?: return false
        if (totalQty <= 0) return false
        val rej = rejectedQty.coerceIn(0, totalQty)
        val updated = lot.copy(
            lotNumber = lotNumber.trim(),
            totalQty = totalQty,
            goodQty = totalQty - rej,
            rejectedQty = rej,
            rejectionReason = rejectionReason?.trim()?.takeIf { it.isNotEmpty() },
            sizeLength = sizeLength,
            sizeWidth = sizeWidth,
            thicknessMm = thicknessMm,
            ply = ply?.trim()?.takeIf { it.isNotEmpty() },
            pressure = pressure?.trim()?.takeIf { it.isNotEmpty() },
            temperature = temperature?.trim()?.takeIf { it.isNotEmpty() },
            inTime = inTime?.trim()?.takeIf { it.isNotEmpty() },
            outTime = outTime?.trim()?.takeIf { it.isNotEmpty() },
            productName = productName?.trim()?.takeIf { it.isNotEmpty() },
            glueLine = glueLine?.trim()?.takeIf { it.isNotEmpty() },
            naValue = naValue?.trim()?.takeIf { it.isNotEmpty() },
            notes = notes?.trim()?.takeIf { it.isNotEmpty() },
        )
        applyLotUpdate(updated)
        data.entries.firstOrNull { it.id == updated.entryId }?.let { applyEntryUpdate(recompute(it)) }
        return true
    }

    // ---- End-of-day production items (Hot Press) ----

    private suspend fun applyItemUpdate(item: ProductionItem) {
        val queue = data.pendingItems.filter { it.clientId != item.clientId } + item
        set(
            data.copy(
                items = data.items.map { if (it.clientId == item.clientId) item else it },
                pendingItems = queue,
            )
        )
        try {
            withAuth { syncPendingItems(it) }
        } catch (_: Exception) {
            // Offline: stays queued and syncs later.
        }
    }

    suspend fun addItem(
        entryClientId: String,
        sizeLength: Double?,
        sizeWidth: Double?,
        thicknessMm: Int?,
        pcs: Int,
        rejectedPcs: Int,
        glueLine: String?,
        naValue: String?,
        productName: String?,
        ply: String? = null,
        outTime: String? = null,
    ): Boolean {
        val entry = data.entries.firstOrNull { it.clientId == entryClientId } ?: return false
        val entryId = entry.id ?: return false
        val item = ProductionItem(
            id = newId(),
            factoryId = entry.factoryId ?: data.profile?.factoryId,
            entryId = entryId,
            sizeLength = sizeLength,
            sizeWidth = sizeWidth,
            thicknessMm = thicknessMm,
            pcs = pcs.coerceAtLeast(0),
            rejectedPcs = rejectedPcs.coerceIn(0, pcs.coerceAtLeast(0)),
            glueLine = glueLine?.trim()?.takeIf { it.isNotEmpty() },
            naValue = naValue?.trim()?.takeIf { it.isNotEmpty() },
            productName = productName?.trim()?.takeIf { it.isNotEmpty() },
            ply = ply?.trim()?.takeIf { it.isNotEmpty() },
            outTime = outTime?.trim()?.takeIf { it.isNotEmpty() },
            createdBy = data.session?.userId,
            clientId = newId(),
        )
        set(data.copy(items = data.items + item))
        applyItemUpdate(item)
        return true
    }

    suspend fun updateItem(
        itemClientId: String,
        sizeLength: Double?,
        sizeWidth: Double?,
        thicknessMm: Int?,
        pcs: Int,
        rejectedPcs: Int,
        glueLine: String?,
        naValue: String?,
        productName: String?,
        ply: String? = null,
        outTime: String? = null,
    ): Boolean {
        val item = data.items.firstOrNull { it.clientId == itemClientId } ?: return false
        val updated = item.copy(
            sizeLength = sizeLength,
            sizeWidth = sizeWidth,
            thicknessMm = thicknessMm,
            pcs = pcs.coerceAtLeast(0),
            rejectedPcs = rejectedPcs.coerceIn(0, pcs.coerceAtLeast(0)),
            glueLine = glueLine?.trim()?.takeIf { it.isNotEmpty() },
            naValue = naValue?.trim()?.takeIf { it.isNotEmpty() },
            productName = productName?.trim()?.takeIf { it.isNotEmpty() },
            ply = ply?.trim()?.takeIf { it.isNotEmpty() },
            outTime = outTime?.trim()?.takeIf { it.isNotEmpty() },
        )
        applyItemUpdate(updated)
        return true
    }

    suspend fun deleteItem(itemClientId: String) {
        val item = data.items.firstOrNull { it.clientId == itemClientId } ?: return
        set(
            data.copy(
                items = data.items.filter { it.clientId != itemClientId },
                pendingItems = data.pendingItems.filter { it.clientId != itemClientId },
                pendingItemDeletes = data.pendingItemDeletes + itemClientId,
            )
        )
        try {
            withAuth { syncItemDeletes(it) }
        } catch (_: Exception) {
        }
    }

    // ---- Finishing workflow ----

    private suspend fun applyBatchUpdate(batch: FinishingBatch) {
        val queue = data.pendingBatches.filter { it.clientId != batch.clientId } + batch
        set(
            data.copy(
                batches = data.batches.map { if (it.clientId == batch.clientId) batch else it },
                pendingBatches = queue,
            )
        )
        try {
            withAuth { syncPendingBatches(it) }
        } catch (_: Exception) {
            // Offline: stays queued and syncs later.
        }
    }

    /** Pull qty pcs of a Hot Press stock line into this Finishing shift. */
    suspend fun addBatch(
        entryClientId: String,
        sourceItemId: String?,
        productName: String,
        thicknessMm: Int?,
        sizeLength: Double?,
        sizeWidth: Double?,
        productionDate: String?,
        qtyPulled: Int,
        lotNo: String? = null,
        pullSource: String? = null,
    ): Boolean {
        val entry = data.entries.firstOrNull { it.clientId == entryClientId } ?: return false
        val entryId = entry.id ?: return false
        if (qtyPulled <= 0) return false
        val batch = FinishingBatch(
            id = newId(),
            factoryId = entry.factoryId ?: data.profile?.factoryId,
            entryId = entryId,
            sourceItemId = sourceItemId,
            productName = productName,
            thicknessMm = thicknessMm,
            sizeLength = sizeLength,
            sizeWidth = sizeWidth,
            productionDate = productionDate,
            qtyPulled = qtyPulled,
            lotNo = lotNo?.trim()?.takeIf { it.isNotEmpty() },
            pullSource = pullSource,
            createdBy = data.session?.userId,
            clientId = newId(),
        )
        set(data.copy(batches = data.batches + batch))
        applyBatchUpdate(batch)
        return true
    }

    /** First / final checking report values (null = leave unchanged). */
    suspend fun updateBatch(
        batchClientId: String,
        bocketPcs: Int?,
        checkThickness: String?,
        pendingProcess: Int?,
        readyDispatch: Int?,
        repairingB: Int?,
        lotNo: String? = null,
        notes: String? = null,
    ): Boolean {
        val batch = data.batches.firstOrNull { it.clientId == batchClientId } ?: return false
        val updated = batch.copy(
            bocketPcs = bocketPcs ?: batch.bocketPcs,
            checkThickness = checkThickness?.trim()?.takeIf { it.isNotEmpty() } ?: batch.checkThickness,
            pendingProcess = pendingProcess ?: batch.pendingProcess,
            readyDispatch = readyDispatch ?: batch.readyDispatch,
            repairingB = repairingB ?: batch.repairingB,
            lotNo = lotNo ?: batch.lotNo,
            notes = notes ?: batch.notes,
        )
        applyBatchUpdate(updated)
        return true
    }

    /** Record a dispatch against a finishing lot (product details follow the lot). */
    suspend fun addDispatch(
        entryClientId: String,
        lotNo: String,
        qty: Int,
        consignee: String?,
        vehicleNo: String?,
    ): Boolean {
        val entry = data.entries.firstOrNull { it.clientId == entryClientId } ?: return false
        val entryId = entry.id ?: return false
        val lot = lotNo.trim()
        if (lot.isEmpty() || qty <= 0) return false
        val source = data.batches.firstOrNull { it.lotNo?.trim()?.equals(lot, ignoreCase = true) == true }
        val d = Dispatch(
            id = newId(),
            factoryId = entry.factoryId ?: data.profile?.factoryId,
            entryId = entryId,
            lotNo = lot,
            productName = source?.productName ?: "",
            thicknessMm = source?.thicknessMm,
            sizeLength = source?.sizeLength,
            sizeWidth = source?.sizeWidth,
            qty = qty,
            consignee = consignee?.trim()?.takeIf { it.isNotEmpty() },
            vehicleNo = vehicleNo?.trim()?.takeIf { it.isNotEmpty() },
            createdBy = data.session?.userId,
            clientId = newId(),
        )
        set(data.copy(dispatches = data.dispatches + d))
        val queue = data.pendingDispatches.filter { it.clientId != d.clientId } + d
        set(data.copy(pendingDispatches = queue))
        try {
            withAuth { syncPendingDispatches(it) }
        } catch (_: Exception) {
            // Offline: stays queued and syncs later.
        }
        return true
    }

    suspend fun deleteDispatch(dispatchClientId: String) {
        val d = data.dispatches.firstOrNull { it.clientId == dispatchClientId } ?: return
        set(
            data.copy(
                dispatches = data.dispatches.filter { it.clientId != dispatchClientId },
                pendingDispatches = data.pendingDispatches.filter { it.clientId != dispatchClientId },
                pendingDispatchDeletes = data.pendingDispatchDeletes + dispatchClientId,
            )
        )
        try {
            withAuth { syncDispatchDeletes(it) }
        } catch (_: Exception) {
        }
    }

    /**
     * Auto-generate end-of-day items from the entry's lots: lots are grouped by
     * product / thickness / size and the pcs summed. Groups already covered by
     * an existing EOD row are skipped. Returns the number of rows created.
     */
    suspend fun generateEodItems(entryClientId: String): Int {
        val entry = data.entries.firstOrNull { it.clientId == entryClientId } ?: return -1
        val entryId = entry.id ?: return -1
        val entryLots = data.lots.filter { it.entryId == entryId }
        if (entryLots.isEmpty()) return 0
        data class Key(val p: String, val t: Int?, val l: Double?, val w: Double?, val ply: String?)
        val existingKeys = data.items.filter { it.entryId == entry.id }.map {
            Key(it.productName?.trim()?.lowercase() ?: "", it.thicknessMm, it.sizeLength, it.sizeWidth, it.ply)
        }.toSet()
        var created = 0
        for ((key, group) in entryLots.groupBy {
            Key(it.productName?.trim()?.lowercase() ?: "", it.thicknessMm, it.sizeLength, it.sizeWidth, it.ply?.trim())
        }) {
            if (key in existingKeys) continue
            val first = group.first()
            val item = ProductionItem(
                id = newId(),
                factoryId = entry.factoryId ?: data.profile?.factoryId,
                entryId = entryId,
                sizeLength = first.sizeLength,
                sizeWidth = first.sizeWidth,
                thicknessMm = first.thicknessMm,
                ply = first.ply,
                inTime = group.mapNotNull { it.inTime }.minOrNull(),
                outTime = group.mapNotNull { it.outTime }.maxOrNull(),
                pcs = group.sumOf { it.totalQty },
                rejectedPcs = group.sumOf { it.rejectedQty },
                productName = first.productName,
                createdBy = data.session?.userId,
                clientId = newId(),
            )
            set(data.copy(items = data.items + item))
            applyItemUpdate(item)
            created++
        }
        return created
    }

    suspend fun deleteBatch(batchClientId: String) {
        val batch = data.batches.firstOrNull { it.clientId == batchClientId } ?: return
        set(
            data.copy(
                batches = data.batches.filter { it.clientId != batchClientId },
                pendingBatches = data.pendingBatches.filter { it.clientId != batchClientId },
                pendingBatchDeletes = data.pendingBatchDeletes + batchClientId,
            )
        )
        try {
            withAuth { syncBatchDeletes(it) }
        } catch (_: Exception) {
        }
    }

    suspend fun deleteLot(lotClientId: String) {
        val lot = data.lots.firstOrNull { it.clientId == lotClientId } ?: return
        set(
            data.copy(
                lots = data.lots.filter { it.clientId != lotClientId },
                pendingLots = data.pendingLots.filter { it.clientId != lotClientId },
                pendingLotDeletes = data.pendingLotDeletes + lotClientId,
            )
        )
        data.entries.firstOrNull { it.id == lot.entryId }?.let { applyEntryUpdate(recompute(it)) }
        try {
            withAuth { syncLotDeletes(it) }
        } catch (_: Exception) {
        }
    }

    // ---- Product catalog (owner/admins) ----

    suspend fun addProduct(name: String, category: String) {
        val p = Product(
            clientId = newId(),
            factoryId = data.profile?.factoryId,
            name = name.trim(),
            category = category,
        )
        set(
            data.copy(
                products = data.products + p,
                pendingProducts = data.pendingProducts + p,
            )
        )
        try {
            withAuth { syncPendingProducts(it) }
        } catch (_: Exception) {
            // Offline: stays queued and syncs later.
        }
    }

    suspend fun updateProduct(p: Product) {
        val queue = data.pendingProducts.filter { it.clientId != p.clientId } + p
        set(
            data.copy(
                products = data.products.map { if (it.clientId == p.clientId) p else it },
                pendingProducts = queue,
            )
        )
        try {
            withAuth { syncPendingProducts(it) }
        } catch (_: Exception) {
            // Offline: stays queued and syncs later.
        }
    }

    suspend fun deleteProduct(productClientId: String) {
        set(
            data.copy(
                products = data.products.filter { it.clientId != productClientId },
                pendingProducts = data.pendingProducts.filter { it.clientId != productClientId },
                pendingProductDeletes = data.pendingProductDeletes + productClientId,
            )
        )
        try {
            withAuth { syncProductDeletes(it) }
        } catch (_: Exception) {
            // Offline: delete queued and syncs later.
        }
    }

    /** Remove a wrong/false entry. Lots cascade on the server. */
    suspend fun deleteEntry(entryClientId: String) {
        val entry = data.entries.firstOrNull { it.clientId == entryClientId } ?: return
        set(
            data.copy(
                entries = data.entries.filter { it.clientId != entryClientId },
                pending = data.pending.filter { it.clientId != entryClientId },
                lots = data.lots.filter { it.entryId != entry.id },
                pendingLots = data.pendingLots.filter { it.entryId != entry.id },
                items = data.items.filter { it.entryId != entry.id },
                pendingItems = data.pendingItems.filter { it.entryId != entry.id },
                batches = data.batches.filter { it.entryId != entry.id },
                pendingBatches = data.pendingBatches.filter { it.entryId != entry.id },
                dispatches = data.dispatches.filter { it.entryId != entry.id },
                pendingDispatches = data.pendingDispatches.filter { it.entryId != entry.id },
                pendingEntryDeletes = data.pendingEntryDeletes + entryClientId,
            )
        )
        try {
            withAuth { syncEntryDeletes(it) }
        } catch (_: Exception) {
        }
    }

    private suspend fun syncEntryDeletes(token: String) {
        val ids = data.pendingEntryDeletes
        if (ids.isEmpty()) return
        val remaining = mutableListOf<String>()
        for (cid in ids) {
            try {
                api.deleteRows("production_entries", "client_id", cid, token)
            } catch (_: Exception) {
                remaining.add(cid)
            }
        }
        if (remaining.size != ids.size) {
            set(data.copy(pendingEntryDeletes = remaining))
        }
    }

    // ---- Team management (owner / admin) ----

    suspend fun removeTeamMember(profileId: String) {
        set(data.copy(team = data.team.filter { it.id != profileId }))
        try {
            withAuth { token -> api.deleteRows("profiles", "id", profileId, token) }
        } catch (_: Exception) {
        }
    }

    suspend fun updateTeamMember(profileId: String, role: String?, departmentId: String?) {
        val body = buildJsonObject {
            role?.let { put("role", it) }
            put("department_id", departmentId)
        }
        set(
            data.copy(
                team = data.team.map {
                    if (it.id == profileId) {
                        it.copy(
                            role = role ?: it.role,
                            departmentId = if (role == null || role == "supervisor") departmentId else null,
                        )
                    } else {
                        it
                    }
                }
            )
        )
        try {
            withAuth { token -> api.patch("profiles", "id=eq.$profileId", body, token) }
        } catch (_: Exception) {
        }
    }

    // ---- Employees directory (owner / admin) ----

    /**
     * Owner creates a supervisor account outright: signs the account up with a
     * temporary password (without touching the owner's session), attaches the
     * supervisor profile to this factory and assigns the department.
     */
    suspend fun createSupervisor(fullName: String, contact: String, password: String, departmentId: String?) {
        val code = data.factory?.code ?: throw ApiError("Factory code missing")
        val isPhone = isPhoneInput(contact)
        val phone = if (isPhone) phoneDigits(contact) else null
        val email = if (isPhone) phoneEmail(phoneDigits(contact)) else contact.trim()
        val resp = api.signUp(email, password)
        val newTok = resp["access_token"]?.jsonPrimitive?.content
            ?: throw ApiError("Could not create the account (email may already be registered)")
        val newUid = resp["user"]?.jsonObject?.get("id")?.jsonPrimitive?.content
            ?: throw ApiError("Unexpected sign-up response")
        api.rpc(
            "signup_profile",
            buildJsonObject {
                put("p_full_name", fullName.trim())
                put("p_factory_code", code)
                put("p_role", "supervisor")
                put("p_phone", phone)
            },
            newTok,
        )
        if (departmentId != null || phone != null) {
            data.session?.accessToken?.let { myTok ->
                api.patch(
                    "profiles",
                    "id=eq.$newUid",
                    buildJsonObject {
                        if (departmentId != null) put("department_id", departmentId)
                        if (phone != null) put("phone", phone)
                    },
                    myTok,
                )
            }
        }
        // Pull the new member into the team list.
        try { withAuth { loadAll() } } catch (_: Exception) {}
    }

    private suspend fun syncProfileDeletes(token: String) {
        val ids = data.pendingProfileDeletes
        if (ids.isEmpty()) return
        // Kept for future offline team edits; removals currently run online only.
        set(data.copy(pendingProfileDeletes = emptyList()))
    }

    suspend fun addDepartment(name: String, section: String = "standard"): Boolean {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return false
        if (data.departments.any { it.name.equals(trimmed, ignoreCase = true) }) return true
        val dept = Department(id = newId(), factoryId = data.profile?.factoryId, name = trimmed, section = section)
        set(data.copy(departments = mergeDepartments(data.departments, listOf(dept))))
        try {
            withAuth { token ->
                api.insert(
                    "departments",
                    JsonArray(listOf(repoJson.encodeToJsonElement(Department.serializer(), dept))),
                    token,
                )
            }
        } catch (_: Exception) {
            // Offline: stays locally and merges on the next pull.
        }
        return true
    }

    suspend fun deleteDepartment(id: String) {
        try {
            withAuth { token -> api.deleteRows("departments", "id", id, token) }
        } catch (_: Exception) {
        }
        set(
            data.copy(
                departments = data.departments.filter { it.id != id },
                entries = data.entries.filter { it.departmentId != id },
            )
        )
    }

    suspend fun clearDemoData() {
        try {
            withAuth { token ->
                api.deleteRows("lots", "is_demo", "true", token)
                api.deleteRows("production_items", "is_demo", "true", token)
                api.deleteRows("finishing_batches", "is_demo", "true", token)
                api.deleteRows("dispatches", "is_demo", "true", token)
                api.deleteRows("production_entries", "is_demo", "true", token)
            }
        } catch (_: Exception) {
        }
        set(
            data.copy(
                entries = data.entries.filter { !it.isDemo },
                lots = data.lots.filter { !it.isDemo },
                pendingLots = data.pendingLots.filter { !it.isDemo },
                items = data.items.filter { !it.isDemo },
                batches = data.batches.filter { !it.isDemo },
                dispatches = data.dispatches.filter { !it.isDemo },
                pendingDispatches = data.pendingDispatches.filter { !it.isDemo },
                demoSeeded = true,
            )
        )
    }

    // ---- Demo data ----

    private suspend fun seedDemoData(token: String, factoryId: String) {
        val demoDepts = listOf(
            Department(id = newId(), factoryId = factoryId, name = "Hot Press", section = "hot_press"),
            Department(id = newId(), factoryId = factoryId, name = "Finishing", section = "finishing"),
            Department(id = newId(), factoryId = factoryId, name = "Dispatch", section = "dispatch"),
        )
        val rnd = Random(42)
        val targets = mapOf("Hot Press" to 240, "Finishing" to 200, "Dispatch" to 200)
        val fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val lotFmt = DateTimeFormatter.ofPattern("ddMM")
        val demoEntries = mutableListOf<ProductionEntry>()
        val demoLots = mutableListOf<Lot>()
        for (daysAgo in 0..2) {
            val date = LocalDate.now().minusDays(daysAgo.toLong())
            demoDepts.forEachIndexed { index, dept ->
                val shift = if (index % 2 == 0) 0 else 1
                if (daysAgo == 0 && shift == 1) return@forEachIndexed
                val target = targets.getValue(dept.name)
                val produced = (target * (0.74f + rnd.nextFloat() * 0.24f)).toInt()
                val rejected = (produced * (0.015f + rnd.nextFloat() * 0.045f)).toInt()
                val finalized = daysAgo > 0
                val entry = ProductionEntry(
                    id = newId(),
                    factoryId = factoryId,
                    createdBy = data.session?.userId,
                    departmentId = dept.id,
                    entryDate = date.format(fmt),
                    lotNumber = "LOT-${date.format(lotFmt)}-${index + 1}",
                    targetQty = target,
                    producedQty = produced,
                    rejectedQty = rejected,
                    downtimeMinutes = listOf(0, 15, 30, 45, 90).random(rnd),
                    pendingQty = (target - produced).coerceAtLeast(0),
                    notes = "Demo data — replace with your own entries",
                    status = if (finalized) "finalized" else "open",
                    finalizedAt = if (finalized) date.atTime(20, 0).toString() else null,
                    isDemo = true,
                    clientId = newId(),
                )
                demoEntries.add(entry)
                // Split the day's output into lots, the way it would really accumulate.
                var done = 0
                var li = 1
                while (done < produced) {
                    val size = minOf(produced - done, if (produced - done > 100) 60 + rnd.nextInt(50) else produced - done)
                    val startRej = (rejected.toFloat() * done / produced).roundToInt()
                    val endRej = (rejected.toFloat() * (done + size) / produced).roundToInt()
                    demoLots.add(
                        Lot(
                            id = newId(),
                            factoryId = factoryId,
                            entryId = entry.id!!,
                            lotNumber = "LOT-${date.format(lotFmt)}-${index + 1}.$li",
                            totalQty = size,
                            goodQty = size - (endRej - startRej),
                            rejectedQty = endRej - startRej,
                            createdBy = data.session?.userId,
                            isDemo = true,
                            clientId = newId(),
                        )
                    )
                    done += size
                    li++
                }
            }
        }
        set(
            data.copy(
                departments = mergeDepartments(data.departments, demoDepts),
                entries = mergeEntries(demoEntries, data.entries),
                lots = mergeLots(demoLots, data.lots),
                demoSeeded = true,
            )
        )
        try {
            api.insert(
                "departments",
                JsonArray(demoDepts.map { repoJson.encodeToJsonElement(Department.serializer(), it) }),
                token,
            )
            api.insert(
                "production_entries",
                JsonArray(demoEntries.map { entryPayload(it) }),
                token,
            )
            api.insert(
                "lots",
                JsonArray(demoLots.map { lotPayload(it) }),
                token,
            )
        } catch (_: Exception) {
            // Offline: demo rows live locally and are clearly labelled.
        }
    }
}
