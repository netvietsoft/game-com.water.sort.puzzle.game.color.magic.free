# AGENTS.md — HIẾN PHÁP DÀNH CHO TẤT CẢ AI AGENT (V2.1.2)

Tài liệu này cùng với [`Docs/rules.md`](file:///E:/Decompiler/GAME/water%20sort/com.water.sort.puzzle.game.color.magic.free/CONVERT/Docs/rules.md) là **Canonical Runtime Law** của dự án `com.nextai.global.watersort`, triển khai đúng Meta-Standard tại [`VAN-HANH/Development_Workspace_Standard_V2.1_Design_Gated 29-9-2026.txt`](file:///E:/Decompiler/GAME/water%20sort/com.water.sort.puzzle.game.color.magic.free/VAN-HANH/Development_Workspace_Standard_V2.1_Design_Gated%2029-9-2026.txt).

---

## 1. START PROTOCOL BẮT BUỘC (18 BƯỚC)
Mọi Agent trước khi thực hiện bất kỳ thay đổi nào bắt buộc tuân thủ:
1. Đọc [`README.md`](file:///E:/Decompiler/GAME/water%20sort/com.water.sort.puzzle.game.color.magic.free/CONVERT/README.md).
2. Đọc [`AGENTS.md`](file:///E:/Decompiler/GAME/water%20sort/com.water.sort.puzzle.game.color.magic.free/CONVERT/AGENTS.md).
3. Đọc [`Docs/rules.md`](file:///E:/Decompiler/GAME/water%20sort/com.water.sort.puzzle.game.color.magic.free/CONVERT/Docs/rules.md).
4. Đọc [`PROJECT_ERROR.md`](file:///E:/Decompiler/GAME/water%20sort/com.water.sort.puzzle.game.color.magic.free/CONVERT/PROJECT_ERROR.md) và tra cứu theo module, tag, error signature của task.
5. Đọc [`ACQUIREMENTS.md`](file:///E:/Decompiler/GAME/water%20sort/com.water.sort.puzzle.game.color.magic.free/CONVERT/ACQUIREMENTS.md) và áp dụng các mục `VALIDATED` / `STANDARD`.
6. Đọc tài liệu Architecture liên quan trong [`Docs/Architecture/`](file:///E:/Decompiler/GAME/water%20sort/com.water.sort.puzzle.game.color.magic.free/CONVERT/Docs/Architecture).
7. Đọc SPEC và Task được giao tại [`VAN-HANH/NHIEM-VU/`](file:///E:/Decompiler/GAME/water%20sort/com.water.sort.puzzle.game.color.magic.free/VAN-HANH/NHIEM-VU).
8. Kiểm tra [`.ai/locks.json`](file:///E:/Decompiler/GAME/water%20sort/com.water.sort.puzzle.game.color.magic.free/CONVERT/.ai/locks.json).
9. Kiểm tra `git status`.
10. Kiểm tra branch/worktree đang làm việc.
11. Không sửa file ngoài phạm vi `files_allowed` của task.
12. Không bắt đầu code nếu chưa hiểu rõ `acceptance_criteria`.
13. Được phép sử dụng dữ liệu phân tích và tài nguyên đã trích xuất từ [`SOURCE/`](file:///E:/Decompiler/GAME/water%20sort/com.water.sort.puzzle.game.color.magic.free/SOURCE), nhưng phải làm sạch hoàn toàn thương hiệu gốc.
14. Tuân thủ chính sách thư viện trong `Docs/rules.md`.
15. Chỉ viết comment/JSDoc/KDoc cho Public API, thuật toán phức tạp (như BFS Solver, Liquid Physics), logic bảo mật và lý do thiết kế (`WHY`), không lặp lại `WHAT`.
16. Đọc [`UPDATETODOS.md`](file:///E:/Decompiler/GAME/water%20sort/com.water.sort.puzzle.game.color.magic.free/CONVERT/UPDATETODOS.md) và [`Tasksrequiring.md`](file:///E:/Decompiler/GAME/water%20sort/com.water.sort.puzzle.game.color.magic.free/CONVERT/Tasksrequiring.md).
17. Duy trì bộ nhớ vận hành tại `PROJECT_MEMORY.md` và `TASK_LOG.md`.
18. Trước khi kết thúc task, cập nhật `PROJECT_ERROR.md` / `ACQUIREMENTS.md` và nộp báo cáo tại [`VAN-HANH/AGENT-BAO-CAO/`](file:///E:/Decompiler/GAME/water%20sort/com.water.sort.puzzle.game.color.magic.free/VAN-HANH/AGENT-BAO-CAO).

---

## 2. 24 LUẬT CỨNG (HARD RULES)
1. Không sửa code/config/data khi không có `TASK ID` hợp lệ.
2. Không sửa file ngoài phạm vi task.
3. Không sửa file đang bị khóa trong `.ai/locks.json`.
4. Không commit trực tiếp vào nhánh `main` khi chưa qua gate.
5. Không bao giờ sửa kết quả kỳ vọng của test chỉ để làm test xanh.
6. Không xóa test đang lỗi.
7. Không skip/disable test khi chưa có phê duyệt rõ ràng.
8. Không tắt lint, typecheck hoặc security check.
9. Không cài thêm dependency không cần thiết.
10. Không thay đổi kiến trúc khi chưa có ADR.
11. Không thay đổi database schema khi chưa có migration/schema script.
12. Không làm lộ secret/credential.
13. Không tự động chạy lệnh Git hủy diệt (`reset --hard`, `clean -fd`).
14. Không `git push --force`.
15. Luôn chạy kiểm chứng (build/test) trước khi báo cáo hoàn thành.
16. Luôn cập nhật trạng thái task.
17. Luôn cập nhật Changelog cho các thay đổi có ý nghĩa.
18. Luôn tạo handoff khi kết thúc phiên.
19. Dừng vòng lặp tự sửa sau tối đa 5 chu kỳ (`max_fix_cycles: 5`).
20. Không đoán mò trạng thái dự án; phải kiểm tra code/docs/state thực tế.
21. Luôn đọc `PROJECT_ERROR.md` và `ACQUIREMENTS.md` trước khi lập kế hoạch.
22. Không đánh dấu lỗi là `RESOLVED` nếu chưa có kiểm chứng lặp lại được và biện pháp phòng ngừa.
23. Luôn cập nhật tri thức dự án bền vững khi phát hiện lỗi hoặc bài học tái sử dụng.
24. Tuyệt đối không lưu secret thật vào các file bộ nhớ dự án.

---

## 3. THỨ TỰ ƯU TIÊN KHI XUNG ĐỘT (PRECEDENCE)
`Security/Legal` → `AGENTS.md` → `Docs/rules.md` → `Approved ADR / Contract / Spec` → `Task Record`.
