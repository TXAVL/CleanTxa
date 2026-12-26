package com.txa.cleantxa.dulieu

import org.json.JSONObject

/**
 * Giao diện cho Home sạch: các khoá config.json của launcher (upstream themes/README.md)
 * cộng một ảnh nền tuỳ chọn trong assets/theme/.
 */
data class Theme(
    val id: String,
    val tenVi: String,
    val tenEn: String,
    val moTaVi: String,
    val moTaEn: String,
    val cauHinh: Map<String, Any>,
    val anhNen: String? = null,
    val mau: List<Long>,
    /** Thư mục assets chứa BỘ ảnh nền xoay vòng (đẩy vào wallpapers/ của launcher); ảnh xem trước trong app. */
    val boAnh: String? = null,
    val anhXem: String? = null,
) {
    fun ghiVao(o: JSONObject) {
        cauHinh.forEach { (k, v) -> o.put(k, v) }
        o.put("wallpaper", anhNen != null || boAnh != null)
        // Lần sau kết nối lại: mở đúng theme này, và biết khoá nào do theme ghi chứ không phải người dùng bật.
        o.put("vgs_theme", id)
    }
}

val THEMES = listOf(
    Theme("cleantxa", "CleanTxa", "CleanTxa", "Nền xanh ngọc đặc trưng, bầu trời đổi sắc theo giờ", "Signature teal backdrop, sky follows the time of day",
        mapOf("background_color" to "#0B1118", "sky_intensity" to 55, "dock_band" to false), null, listOf(0xFF0B1118, 0xFF0E3B37, 0xFF2EC4B6)),
    // Kiểu Apple TV (góp ý kimhuenguyen1964 24/10/2026, Alex 25/10): nửa trên phủ màu + ảnh của app đang chọn như top
    // shelf của tvOS, tên app lớn, dock kính mờ, ô icon đều, viền chọn trắng, không lời chào, các hàng mờ dần dưới đồng hồ.
    Theme("apple-tv", "Kiểu Apple TV", "Apple TV style", "Nền theo màu app đang chọn, dock kính mờ, ô icon đều", "Backdrop in the focused app's colour, frosted dock, even icon tiles",
        mapOf("background_color" to "#000000", "cinematic_home" to true, "cinematic_dots" to false, "cinematic_art" to 70,
            "cinematic_scrim" to 60, "cinematic_white_focus" to true, "uniform_tiles" to true, "dock_glass" to true,
            "show_greeting" to false, "header_white" to true, "fade_rows" to true, "rows_below_dock" to 1, "columns" to 5,
            "rows_offset_dp" to 90),
        null, listOf(0xFF7A0A14, 0xFF0B3A6E, 0xFF050505)),
    // Kiểu macOS (Alex 27/10/2026): nền lượn tím–hồng kiểu Sequoia với logo VGS ở giữa (vẽ bằng code, logo/vgs-mono.png),
    // thanh menu mờ trên cùng (top_bar_band), một hàng app kính mờ sát đáy như Dock, nút tròn nhỏ góc phải.
    Theme("macos", "Kiểu macOS", "macOS style", "Thanh menu mờ, Dock kính sát đáy", "Translucent menu bar, glass Dock at the bottom",
        mapOf("background_color" to "#0B0820", "top_bar_band" to true, "dock_row" to true, "single_row" to true, "dock_band_all" to true,
            "dock_glass" to true, "uniform_tiles" to true, "show_greeting" to false, "header_white" to true,
            "icon_only_buttons" to true, "icon_only_inputs" to true, "rows_offset_dp" to 300, "columns" to 12, "dock_center" to true, "app_glow" to true, "advanced_effects" to true,
            "header_scale" to 80, "wallpaper_true_color" to true),
        "theme/macos.jpg", listOf(0xFF2A1A7A, 0xFF7C3AED, 0xFFDB2777)),
    Theme("aurora", "Cực quang", "Aurora", "Dải xanh ngọc và tím trên nền navy", "Teal and violet bands on navy",
        mapOf("background_color" to "#070A14", "dock_band" to false), "theme/aurora.jpg", listOf(0xFF0E4F5C, 0xFF3B1E6E)),
    Theme("bau-troi", "Bầu trời theo giờ", "Time-of-day sky", "Nền đổi màu theo giờ trong ngày", "Background follows the time of day",
        mapOf("sky_intensity" to 70, "dock_band" to false), null, listOf(0xFF1B2B5A, 0xFF5A3A4A)),
    Theme("dien-anh", "Điện ảnh", "Cinematic", "Ảnh app đang chọn phủ kín nửa trên", "The focused app's artwork fills the top",
        mapOf("cinematic_home" to true, "sky_intensity" to 35), null, listOf(0xFF4A0A0A, 0xFF101010)),
    // Scenes của CleanYourTV (manas-04): 14 tranh phong cảnh tối vẽ bằng code, tự đổi mỗi giờ (22/10/2026).
    Theme("phong-canh", "Phong cảnh", "Scenes", "14 tranh phong cảnh, tự đổi mỗi giờ", "14 landscapes, a new one every hour",
        mapOf("wallpaper_rotation_minutes" to 60, "dock_band" to false, "background_color" to "#05060A"), null,
        listOf(0xFF1A2236, 0xFF4A3A5A), boAnh = "theme/phong-canh", anhXem = "theme/phong-canh/02-golden-coast.jpg"),
    Theme("toi-gian", "Tối giản", "Minimal", "Nền đen tuyền, gọn nhất", "Pure black, the plainest",
        mapOf("background_color" to "#000000"), null, listOf(0xFF000000, 0xFF111111)),
    Theme("sau-cot", "Nhiều app", "More apps", "6 cột, thấy thêm một hàng app", "6 columns, one more row visible",
        mapOf("columns" to 6, "rows_below_dock" to 1, "background_color" to "#000000"), null, listOf(0xFF111111, 0xFF222233)),
    Theme("oled-luc-bao", "OLED Ngọc lục bảo", "Emerald OLED", "Đen tuyền tiết kiệm OLED, viền sáng xanh lục bảo", "Pure black for OLED, emerald glow accents",
        mapOf("background_color" to "#000000", "sky_intensity" to 0, "dock_glass" to true, "app_glow" to true, "accent_color" to "#10B981"), null, listOf(0xFF000000, 0xFF064E3B, 0xFF10B981)),
    Theme("hoang-hon", "Hoàng hôn ấm", "Warm Sunset", "Tông hổ phách & tím chiều dịu mắt ban đêm", "Warm amber & dusk purple, easy on the eyes at night",
        mapOf("background_color" to "#160C18", "sky_intensity" to 40, "dock_glass" to true, "accent_color" to "#F59E0B", "header_color" to "#FEF3C7"), null, listOf(0xFF160C18, 0xFF4C1D3D, 0xFFD97706)),
    Theme("pho-dem", "Phố đêm Neon", "Neon Night", "Xanh biển sâu & tím neon, khay kính phát sáng", "Deep midnight blue & neon violet, glowing glass dock",
        mapOf("background_color" to "#070B19", "sky_intensity" to 30, "dock_glass" to true, "app_glow" to true, "accent_color" to "#A78BFA", "header_panel" to true), null, listOf(0xFF070B19, 0xFF1E1B4B, 0xFF7C3AED)),
    // Bốn giao diện theo CleanYourTV 3.6 (MIT, Gathin). Chỉ giữ các khoá CleanTxa Home đọc được; nguồn ảnh ở assets/theme/CREDITS-themes.md.
    Theme("onyx", "Đen Onyx", "Onyx", "Nền OLED than đen, không ảnh nền, thật gọn", "Deep OLED charcoal, no wallpaper, very clean",
        mapOf("background_color" to "#0E0F12", "columns" to 5, "sky_intensity" to 0, "show_greeting" to false, "dock_title" to false, "app_glow" to false), null, listOf(0xFF0E0F12, 0xFF1C1E24)),
    Theme("orba", "Sóng đêm", "Orba", "Sóng sáng xanh nửa đêm, quầng sáng quanh app", "Midnight-blue light waves with an app halo",
        mapOf("background_color" to "#000628", "columns" to 5, "wallpaper_dim" to 0, "dock_title" to false, "show_greeting" to false, "app_glow" to true), "theme/orba.jpg", listOf(0xFF000628, 0xFF0B2A7A)),
    Theme("midnight-glass", "Kính nửa đêm", "Midnight glass", "5 nền tối, tự đổi mỗi 30 phút", "5 dark backdrops, changing every 30 minutes",
        mapOf("background_color" to "#0B0818", "columns" to 6, "wallpaper_rotation_minutes" to 30, "wallpaper_dim" to 15, "dock_glass" to true, "app_glow" to true, "header_white" to true),
        null, listOf(0xFF0B0818, 0xFF3B1E6E), boAnh = "theme/midnight-glass", anhXem = "theme/midnight-glass/01-midnight-cinema.jpg"),
    Theme("new-year", "Năm mới", "New Year", "4 ảnh pháo hoa, tự đổi mỗi 20 phút", "4 fireworks photos, changing every 20 minutes",
        mapOf("background_color" to "#05060F", "wallpaper_rotation_minutes" to 20, "wallpaper_dim" to 10, "dock_glass" to true, "dock_title" to false),
        null, listOf(0xFF05060F, 0xFF4A1A4A), boAnh = "theme/new-year", anhXem = "theme/new-year/01-melbourne.jpg"),
)

/** Thành phố cho dòng thời tiết trên Home sạch (weather_lat/lon/place của launcher). */
data class ThanhPho(val ten: String, val lat: Double, val lon: Double)

/**
 * 3.321 phường/xã sau sáp nhập 2025 kèm toạ độ (assets/xa.json, scripts/lam-xa.py) cho thời tiết theo xã (góp ý
 * 23/10/2026). [timXa] tìm không dấu: "ben thanh", "cua lo hoi an"…
 */
object XaPhuong {
    data class Xa(val ten: String, val tinh: String, val lat: Double, val lon: Double) {
        /** Tên ngắn hiện trên tivi: bỏ chữ "Phường"/"Xã"/"Đặc khu". */
        val tenNgan get() = ten.removePrefix("Phường ").removePrefix("Xã ").removePrefix("Đặc khu ")
        val khoaTim by lazy { boDau("$ten $tinh") }
    }
    @Volatile private var ds: List<Xa>? = null
    fun nap(ctx: android.content.Context): List<Xa> = ds ?: runCatching {
        val o = org.json.JSONObject(ctx.assets.open("xa.json").bufferedReader().readText())
        val t = o.getJSONArray("tinh"); val tinh = (0 until t.length()).map { t.getJSONArray(it).getString(0) }
        val x = o.getJSONArray("xa")
        (0 until x.length()).map { i -> x.getJSONArray(i).let { Xa(it.getString(0), tinh[it.getInt(1)], it.getDouble(2), it.getDouble(3)) } }
    }.getOrDefault(emptyList()).also { ds = it }

    fun boDau(s: String): String = java.text.Normalizer.normalize(s.lowercase(), java.text.Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "").replace('đ', 'd')

    /**
     * Thành phố ngoài Việt Nam (25/10/2026, người dùng ở Indonesia, Nhật xin thời tiết nơi mình ở): hỏi dịch vụ tìm địa
     * danh của Open-Meteo, cùng nơi cấp số thời tiết. Bỏ kết quả ở Việt Nam (đã có danh sách xã). Lỗi mạng thì null
     * (3.5.3: tungtom591 ở Nagoya gõ mãi không ra gì mà không biết vì sao, nên màn hình phải phân biệt lỗi với không thấy).
     */
    fun timTheGioi(q: String, tiengViet: Boolean, toiDa: Int = 6, choMs: Int = 5000): List<Xa>? = runCatching {
        val url = java.net.URL("https://geocoding-api.open-meteo.com/v1/search?count=$toiDa&format=json&language=${if (tiengViet) "vi" else "en"}&name=" +
            java.net.URLEncoder.encode(q.trim(), "UTF-8"))
        val c = url.openConnection() as java.net.HttpURLConnection
        c.connectTimeout = choMs; c.readTimeout = choMs
        val j = c.inputStream.bufferedReader().use { org.json.JSONObject(it.readText()) }
        val ds = j.optJSONArray("results") ?: return@runCatching emptyList()
        (0 until ds.length()).map { ds.getJSONObject(it) }.filter { it.optString("country_code") != "VN" }.map { r ->
            Xa(r.optString("name"), listOf(r.optString("admin1"), r.optString("country")).filter { it.isNotBlank() }.joinToString(", "),
                r.optDouble("latitude"), r.optDouble("longitude"))
        }
    }.getOrNull()

    /** Tỉnh / thành phố (34 đơn vị sau sáp nhập 2025) kèm toạ độ, để chọn tỉnh trước rồi tới phường/xã. */
    data class Tinh(val ten: String, val lat: Double, val lon: Double) {
        /** Tên ngắn hiện trên tivi: bỏ chữ "Tỉnh" / "Thành phố". */
        val tenNgan get() = ten.removePrefix("Tỉnh ").removePrefix("Thành phố ")
        val khoaTim by lazy { boDau(ten) }
    }
    @Volatile private var dsTinh: List<Tinh>? = null
    fun napTinh(ctx: android.content.Context): List<Tinh> = dsTinh ?: runCatching {
        val o = org.json.JSONObject(ctx.assets.open("xa.json").bufferedReader().readText())
        val t = o.getJSONArray("tinh")
        (0 until t.length()).map { i -> t.getJSONArray(i).let { Tinh(it.getString(0), it.getDouble(1), it.getDouble(2)) } }
    }.getOrDefault(emptyList()).also { dsTinh = it }

    /** Lọc tỉnh theo chữ gõ không dấu; để trống thì trả cả danh sách. */
    fun timTinh(ds: List<Tinh>, q: String): List<Tinh> {
        val tu = boDau(q).split(' ').filter { it.isNotBlank() }
        return if (tu.isEmpty()) ds else ds.filter { x -> tu.all { x.khoaTim.contains(it) } }
    }

    /** Phường/xã của một tỉnh, xếp theo tên (không dấu). */
    fun xaCuaTinh(ds: List<Xa>, tinh: Tinh): List<Xa> = ds.filter { it.tinh == tinh.ten }.sortedBy { boDau(it.tenNgan) }

    /** Lọc phường/xã trong một danh sách theo chữ gõ không dấu (chỉ xét tên phường/xã, không xét tên tỉnh). */
    fun locXa(ds: List<Xa>, q: String): List<Xa> {
        val tu = boDau(q).split(' ').filter { it.isNotBlank() }
        return if (tu.isEmpty()) ds else ds.filter { x -> boDau(x.ten).let { k -> tu.all { k.contains(it) } } }
    }

    /** Khoảng cách theo đường chim bay (km) giữa hai toạ độ. */
    fun khoangCachKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
            Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) * Math.sin(dLon / 2) * Math.sin(dLon / 2)
        return 2 * 6371.0 * Math.asin(Math.sqrt(a))
    }

    /** Phường/xã gần toạ độ nhất trong [kmToiDa] km; null nếu không có (vd. đang ở nước ngoài). */
    fun gan(ds: List<Xa>, lat: Double, lon: Double, kmToiDa: Double = 30.0): Xa? =
        ds.minByOrNull { khoangCachKm(lat, lon, it.lat, it.lon) }?.takeIf { khoangCachKm(lat, lon, it.lat, it.lon) <= kmToiDa }

    fun timXa(ds: List<Xa>, q: String, toiDa: Int = 8): List<Xa> {
        val tu = boDau(q).split(' ').filter { it.isNotBlank() }
        if (tu.isEmpty()) return emptyList()
        return ds.filter { x -> tu.all { x.khoaTim.contains(it) } }
            .sortedBy { x -> if (boDau(x.tenNgan).startsWith(tu.joinToString(" "))) 0 else 1 }.take(toiDa)
    }
}

val THANH_PHO = listOf(
    ThanhPho("Hà Nội", 21.0285, 105.8542), ThanhPho("TP.HCM", 10.7769, 106.7009), ThanhPho("Đà Nẵng", 16.0544, 108.2022),
    ThanhPho("Hải Phòng", 20.8449, 106.6881), ThanhPho("Cần Thơ", 10.0452, 105.7469), ThanhPho("Vinh", 18.6796, 105.6813),
    ThanhPho("Huế", 16.4637, 107.5909), ThanhPho("Nha Trang", 12.2388, 109.1967), ThanhPho("Đà Lạt", 11.9404, 108.4583),
    ThanhPho("Quy Nhơn", 13.7820, 109.2192), ThanhPho("Buôn Ma Thuột", 12.6667, 108.0500), ThanhPho("Vũng Tàu", 10.3460, 107.0843),
    ThanhPho("Biên Hoà", 10.9574, 106.8426), ThanhPho("Thanh Hoá", 19.8067, 105.7852), ThanhPho("Nam Định", 20.4200, 106.1683),
    ThanhPho("Hạ Long", 20.9599, 107.0425), ThanhPho("Thái Nguyên", 21.5942, 105.8482), ThanhPho("Bắc Ninh", 21.1861, 106.0763),
)
