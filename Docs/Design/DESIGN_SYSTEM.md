# Docs/Design/DESIGN_SYSTEM.md — Hệ Thống Thiết Kế Chuẩn (Canonical Design System)

## 1. Nguyên tắc Thương hiệu & Trải nghiệm (`NextAI Modern Glassmorphism`)
- **Chủ đề chủ đạo**: Không gian phòng thí nghiệm pha lê đêm (`#0F172A` → `#1E293B`) tôn vinh độ rực rỡ của 13 màu chất lỏng.
- **Khả năng Tiếp cận Mù màu (Colorblind Accessibility)**: Mỗi tầng chất lỏng luôn có cả màu nền, viền mặt nước sáng (`meniscus_light`) và biểu tượng ký hiệu hình học (`♦`, `★`, `●`, `▲`, `■`, `✦`, `♥`, `☀`, `♣`, `⬢`, `✿`, `▼`, `◈`) có thể bật/tắt trực tiếp trên HUD.

## 2. Bảng 13 Token Màu Chất Lỏng Chuẩn (Trích xuất từ `colorconfig.json`)

| ID | Token Name | Body Hex | Meniscus Light Hex | Cap/Nut Hex | Symbol | Tên Tiếng Việt |
| :-: | :--- | :---: | :---: | :---: | :---: | :--- |
| 1 | `liquid_1_crimson_ruby` | `#DA2F3D` | `#DD4451` | `#CE2232` | `♦` | Đỏ Ruby |
| 2 | `liquid_2_amber_gold` | `#FEAC1B` | `#FFC050` | `#F1C100` | `★` | Vàng Hổ Phách |
| 3 | `liquid_3_azure_sky` | `#129AD5` | `#32BBF5` | `#009FF1` | `●` | Xanh Lam Ngọc |
| 4 | `liquid_4_lime_emerald` | `#7AA100` | `#99C218` | `#148025` | `▲` | Xanh Lục Bảo |
| 5 | `liquid_5_amethyst_violet` | `#A120EE` | `#BE4CFF` | `#D138D7` | `■` | Tím Thạch Anh |
| 6 | `liquid_6_cobalt_royal` | `#2A59E1` | `#4370F5` | `#3E3EDE` | `✦` | Xanh Hoàng Gia |
| 7 | `liquid_7_sakura_pink` | `#FF78DE` | `#FFA0E8` | `#FC6593` | `♥` | Hồng Anh Đào |
| 8 | `liquid_8_tangerine_flame` | `#EC6914` | `#FE8435` | `#EC6226` | `☀` | Cam Rực Lửa |
| 9 | `liquid_9_deep_forest` | `#00683B` | `#007B57` | `#00CAAB` | `♣` | Xanh Rừng Sâu |
| 10 | `liquid_10_peach_nectar` | `#FABC9B` | `#FFCFB4` | `#BCB6D4` | `⬢` | Cam Đào Nhạt |
| 11 | `liquid_11_lavender_mist` | `#C48DEE` | `#D8A6FF` | `#82CC2B` | `✿` | Tím Oải Hương |
| 12 | `liquid_12_plum_magenta` | `#7D1B72` | `#A31E99` | `#9D5836` | `▼` | Tím Mận Chín |
| 13 | `liquid_13_cocoa_bronze` | `#AB6048` | `#C97A60` | `#312F3E` | `◈` | Nâu Đồng Cổ |

## 3. Thông số Vật lý & Hoạt ảnh Ống nghiệm (`bottleinfo.json`)
- **Dung tích ống chuẩn (`standardCapacity`)**: `4` tầng.
- **Dung tích ống khổng lồ (`bigPipeCapacity`)**: `8` tầng.
- **Độ nhấc ống khi chọn (`liftOffsetY`)**: `-36dp`.
- **Góc nghiêng chuẩn bị rót (`prepareRotateAngleDeg`)**: `63°`.
- **Thời gian hoạt ảnh rót (`pourDurationMs`)**: `420ms`.
