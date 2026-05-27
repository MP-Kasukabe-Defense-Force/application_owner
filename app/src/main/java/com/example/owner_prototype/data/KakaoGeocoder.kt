package com.example.owner_prototype.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

@Serializable
private data class KakaoAddressResponse(
    val documents: List<KakaoDocument>,
    val meta: KakaoMeta
)

@Serializable
private data class KakaoMeta(val total_count: Int)

@Serializable
private data class KakaoDocument(
    val address_type: String,
    val x: String,
    val y: String
)

data class GeoResult(val latitude: Double, val longitude: Double)

object KakaoGeocoder {

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun geocode(address: String, apiKey: String): GeoResult = withContext(Dispatchers.IO) {
        val encoded = URLEncoder.encode(address, "UTF-8")
        val url = URL("https://dapi.kakao.com/v2/local/search/address.json?query=$encoded")
        val conn = url.openConnection() as HttpURLConnection
        try {
            conn.setRequestProperty("Authorization", "KakaoAK $apiKey")
            conn.connect()
            if (conn.responseCode != 200) {
                throw Exception("카카오 API 오류 (${conn.responseCode})")
            }
            val body = conn.inputStream.bufferedReader().readText()
            val response = json.decodeFromString<KakaoAddressResponse>(body)

            if (response.meta.total_count == 0) {
                throw IllegalArgumentException("주소를 찾을 수 없습니다.")
            }
            val doc = response.documents.first()
            if (doc.address_type != "ROAD_ADDR") {
                throw IllegalArgumentException("도로명 주소를 입력해주세요. (예: 부산대학로63번길 2)")
            }
            GeoResult(latitude = doc.y.toDouble(), longitude = doc.x.toDouble())
        } finally {
            conn.disconnect()
        }
    }
}
