package com.ifpd.aiguide

object KnowledgeBase {

    data class QAItem(
        val id: String,
        val category: String,
        val question: String,
        val answer: String,
        val voiceAnswer: String,
        val keywords: List<String>
    )

    val items: List<QAItem> = listOf(
        QAItem("power_on","전원","전원 켜는 방법",
            "전면 하단 전원 버튼을 누르거나\nNFC 카드를 전면 단자에 대세요.",
            "전면 하단의 전원 버튼을 누르거나 NFC 카드를 전면 단자에 대면 전원이 켜집니다.",
            listOf("전원","켜기","시작","부팅","NFC")),
        QAItem("power_off","전원","전원 끄는 방법",
            "전면 하단 전원 버튼을 길게 누르거나\n리모컨 전원 버튼을 누르세요.",
            "전면 하단의 전원 버튼을 길게 누르거나 리모컨의 전원 버튼을 누르면 됩니다.",
            listOf("전원끄기","종료","끄기")),
        QAItem("volume","전원","음량 조절",
            "전면 하단 음량 +/- 버튼 또는\n사이드 메뉴 볼륨 슬라이더를 사용하세요.",
            "전면 하단의 음량 버튼이나 사이드 메뉴의 볼륨 슬라이더로 조절하세요.",
            listOf("음량","볼륨","소리")),
        QAItem("touch_error","전원","터치가 안 될 때",
            "전면 하단의 Touch ON/OFF 스위치를 확인하세요.\n스위치가 꺼져 있으면 터치가 동작하지 않습니다.",
            "전면 하단의 Touch ON/OFF 스위치를 확인하세요. 스위치가 꺼져 있으면 터치가 동작하지 않습니다.",
            listOf("터치","터치안됨","터치오류")),
        QAItem("wb_start","화이트보드","화이트보드 실행",
            "홈 화면에서 화이트보드 아이콘을 누르세요.\n또는 리모컨 홈 버튼 후 화이트보드 선택.",
            "홈 화면에서 화이트보드 아이콘을 누르면 실행됩니다.",
            listOf("화이트보드","판서","필기","시작")),
        QAItem("wb_save","화이트보드","판서 저장",
            "사이드 메뉴 저장 버튼을 누르면\nPDF 또는 이미지로 저장됩니다.",
            "사이드 메뉴에서 저장 버튼을 누르면 PDF 또는 이미지로 저장됩니다.",
            listOf("저장","파일저장","PDF")),
        QAItem("wifi","연결","Wi-Fi 연결",
            "설정 → 네트워크 및 인터넷 → Wi-Fi 켜기\n2.4GHz ~ 6GHz 지원.",
            "설정에서 네트워크 및 인터넷을 선택하고 Wi-Fi를 켜면 연결됩니다.",
            listOf("와이파이","WiFi","인터넷","무선")),
        QAItem("hdmi","연결","외부 PC 연결",
            "후면 HDMI 1,2,3 또는 DP 포트에 케이블 연결 후\n소스 버튼으로 전환하세요.",
            "후면의 HDMI 포트에 케이블을 연결하고 소스 버튼으로 입력 소스를 전환하세요.",
            listOf("HDMI","외부연결","PC연결","노트북")),
        QAItem("clean","관리","화면 청소",
            "부드러운 마른 헝겊으로 닦으세요.\n화학물질, 물 직접 분사 금지.",
            "부드러운 마른 헝겊으로 닦으세요. 물이나 화학물질은 사용하지 마세요.",
            listOf("청소","닦기","화면청소")),
        QAItem("no_sound","오류","소리가 안 날 때",
            "음소거 상태 확인 후\n볼륨이 0인지 확인하세요.",
            "음소거 상태인지 확인하고 볼륨이 0으로 설정되어 있지 않은지 확인하세요.",
            listOf("소리없음","음소거","무음"))
    )

    const val GREETING = "안녕하세요. 전자칠판 AI 안내 시스템입니다. 궁금한 기능을 터치하거나 카테고리를 선택해 주세요."
    const val NOT_FOUND = "해당 내용을 찾을 수 없습니다. 다른 키워드로 검색해 주세요."
    const val SLEEP_WARN = "화면이 곧 절전 모드로 전환됩니다. 계속 사용하시려면 화면을 터치해 주세요."

    val categories = listOf("전원", "화이트보드", "연결", "관리", "오류")

    fun search(query: String): QAItem? {
        if (query.isBlank()) return null
        val q = query.trim().lowercase()
        return items.map { item ->
            val score = item.keywords.count { kw ->
                q.contains(kw.lowercase()) || kw.lowercase().contains(q)
            }
            Pair(item, score)
        }.filter { it.second > 0 }.maxByOrNull { it.second }?.first
    }

    fun byCategory(category: String): List<QAItem> =
        items.filter { it.category == category }
}
