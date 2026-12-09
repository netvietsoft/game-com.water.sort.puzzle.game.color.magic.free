# ADR-001: Tái dựng Android bằng Kotlin + Jetpack Compose & Backend bằng TypeScript + Node.js

- **Status**: `APPROVED`
- **Date**: `2026-10-27`
- **Deciders**: Chủ tịch Tony, Agent 0 (CEO), Agent 1 (Architect)

## Context
Ứng dụng gốc được đóng gói bằng Unity 2022.3.62f2 IL2CPP (nặng 137.49 MB, chứa 10 DEX quảng cáo rác, lộ khóa AES tĩnh và IP HTTP cleartext). Yêu cầu trong `Task.txt` chỉ định tái dựng bằng **Kotlin + Jetpack Compose** cho Android, **TypeScript + Node.js** cho Backend (cổng `1000->10000`), và thêm bản **Web Game HTML5 tổng hợp**.

## Decision
1. **Android**: Sử dụng Kotlin `1.9.24` + Jetpack Compose `1.6.8` với Canvas 2D/Glassmorphism hiệu năng cao, dung lượng APK nhẹ hơn 90% so với bản Unity gốc, khởi động tức thì.
2. **Backend & CMS**: Sử dụng TypeScript + Node.js tích hợp REST API, CMS quản trị, Relational & OLAP Schema, tự động chọn cổng trống trong dải `1000 -> 10000`.
3. **Multi-Game Web Portal**: Xây dựng cổng HTML5 tổng hợp cả 3 biến thể game Water Sort trong Workspace.
