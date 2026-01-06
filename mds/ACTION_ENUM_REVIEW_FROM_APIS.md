# RÀ SOÁT ACTION ENUM TỪ CÁC API THỰC TẾ

## 📊 PHƯƠNG PHÁP

Rà soát tất cả các controller trong hệ thống HIS để tìm các operation thực tế:
- admin-service
- outpatient-service
- pharma-service
- payment-service
- paraclinical-service
- customer-service

## 🔍 CÁC OPERATION THỰC TẾ TỪ API

### 1. **CRUD Cơ bản** ✅
| Action | API Endpoints | Status |
|--------|---------------|--------|
| VIEW | `GET /api/v1/*/search`, `GET /api/v1/*/{id}` | ✅ Có |
| ADD | `POST /api/v1/*` | ✅ Có |
| EDIT | `PUT /api/v1/*/{id}` | ✅ Có |
| DELETE | `DELETE /api/v1/*/{id}` | ✅ Có |

### 2. **Quản lý** ✅
| Action | API Endpoints | Status |
|--------|---------------|--------|
| CONFIG | `@Permission(Action.CONFIG)` | ✅ Có |
| EXPORT | `GET /api/v1/register-service/other-medical-service-orders-list/export`<br>`GET /api/v1/fee/export-invoice/{feeId}` | ✅ Có |
| IMPORT | (Chưa thấy trong API, nhưng cần đối với EXPORT) | ✅ Đã bổ sung |
| PRINT | `@Permission(Action.PRINT)` | ✅ Có |
| **SYNC** | `GET /api/v1/terminal/sync-to-his` | ✅ **BỔ SUNG** |

### 3. **Workflow** ✅
| Action | API Endpoints | Status |
|--------|---------------|--------|
| APPROVE | `POST /api/v1/storage-forecasting/{id}/approve` | ✅ Có |
| REJECT | (Chưa thấy, nhưng cần cho workflow) | ✅ Đã bổ sung |
| CONFIRM | `POST /api/v1/stock-transfer/{id}/confirm`<br>`POST /api/v1/stock-return/{id}/confirm`<br>`POST /api/v1/stock-wastage/{id}/confirm`<br>`POST /api/v1/stock-supplier/{id}/confirm`<br>`POST /api/v1/surgery-procedure/{id}/confirm`<br>`PUT /api/v1/appointment/{id}/confirm` | ✅ Có |
| CANCEL | `POST /api/v1/stock-transfer/{id}/cancel`<br>`POST /api/v1/stock-return/{id}/cancel`<br>`PATCH /api/v1/examination/{examId}/cancel`<br>`PUT /api/v1/appointment/{id}/cancel` | ✅ Có |
| FINISH | (Chưa thấy trong API, nhưng cần cho workflow) | ✅ Đã bổ sung |
| EXECUTE | `PUT /api/v1/register-service/update-execute-parachlinical`<br>`POST /api/v1/surgery-procedure/{registerServiceId}/confirm-execute` | ✅ Có |
| RELEASE | `PATCH /api/v1/surgery-procedure/{id}/release-result` | ✅ Có |

### 4. **Business Operations** ⚠️ **CẦN BỔ SUNG**
| Action | API Endpoints | Status |
|--------|---------------|--------|
| **DISPENSE** | `POST /api/v1/stock-pres/dispense` | ❌ **THIẾU** |
| **DECLINE** | `POST /api/v1/stock-pres/declined`<br>`POST /api/v1/stock-pres/un-declined` | ❌ **THIẾU** |
| **PAY** | `POST /api/v1/stock-pres/pay`<br>`POST /api/v1/stock-pres/pay-by-qr`<br>`POST /api/v1/fee` | ❌ **THIẾU** |
| **PUBLISH** | `POST /api/v1/fee/{invoiceHeaderId}/publish`<br>`POST /invoices/{invoiceHeaderId}/publish` | ❌ **THIẾU** |
| **RETURN** | `POST /api/v1/fee-return` | ❌ **THIẾU** |

### 5. **Data Management** ✅
| Action | API Endpoints | Status |
|--------|---------------|--------|
| RESTORE | (Chưa thấy, nhưng cần cho data recovery) | ✅ Đã bổ sung |
| DUPLICATE | (Chưa thấy, nhưng cần cho clone) | ✅ Đã bổ sung |
| REVERT | (Chưa thấy, nhưng cần cho rollback) | ✅ Đã bổ sung |
| ARCHIVE | (Chưa thấy, nhưng cần cho archive) | ✅ Đã bổ sung |

---

## 📋 TỔNG HỢP CẦN BỔ SUNG

### **Actions cần bổ sung từ API thực tế:**

1. ✅ **SYNC** - Đồng bộ dữ liệu
   - Endpoint: `GET /api/v1/terminal/sync-to-his`
   - Use case: Đồng bộ terminal, sync dữ liệu giữa các hệ thống

2. ✅ **DISPENSE** - Xuất thuốc
   - Endpoint: `POST /api/v1/stock-pres/dispense`
   - Use case: Xuất thuốc từ kho, pharma-specific operation
   - Khác với RELEASE: DISPENSE = xuất từ kho, RELEASE = phát hành kết quả

3. ✅ **DECLINE** - Từ chối đơn thuốc
   - Endpoint: `POST /api/v1/stock-pres/declined`, `/un-declined`
   - Use case: Từ chối đơn thuốc (pharma-specific)
   - Khác với REJECT: DECLINE = từ chối đơn thuốc, REJECT = từ chối chung

4. ✅ **PAY** - Thanh toán
   - Endpoint: `POST /api/v1/stock-pres/pay`, `POST /api/v1/fee`
   - Use case: Thanh toán đơn thuốc, thanh toán viện phí
   - Quan trọng cho payment workflow

5. ✅ **PUBLISH** - Phát hành hóa đơn
   - Endpoint: `POST /api/v1/fee/{invoiceHeaderId}/publish`
   - Use case: Phát hành hóa đơn điện tử
   - Khác với RELEASE: PUBLISH = phát hành hóa đơn, RELEASE = phát hành kết quả

6. ✅ **RETURN** - Hoàn trả
   - Endpoint: `POST /api/v1/fee-return`
   - Use case: Hoàn trả viện phí, hoàn trả đơn hàng
   - Khác với CANCEL: RETURN = hoàn trả (có thể có refund), CANCEL = hủy bỏ

---

## 🎯 SO SÁNH TRƯỚC VÀ SAU

### Trước khi rà soát (19 actions)
```
CRUD: VIEW, ADD, EDIT, DELETE
Quản lý: CONFIG, EXPORT, IMPORT, PRINT
Workflow: APPROVE, REJECT, CONFIRM, CANCEL, FINISH, EXECUTE, RELEASE
Data management: RESTORE, DUPLICATE, REVERT, ARCHIVE
```

### Sau khi rà soát từ API (25 actions)
```
CRUD: VIEW, ADD, EDIT, DELETE
Quản lý: CONFIG, EXPORT, IMPORT, PRINT, SYNC
Workflow: APPROVE, REJECT, CONFIRM, CANCEL, FINISH, EXECUTE, RELEASE
Business operations: DISPENSE, DECLINE, PAY, PUBLISH, RETURN
Data management: RESTORE, DUPLICATE, REVERT, ARCHIVE
```

### Tăng: **+6 actions** (SYNC, DISPENSE, DECLINE, PAY, PUBLISH, RETURN)

---

## 📝 PHÂN BIỆT CÁC ACTION TƯƠNG TỰ

### 1. DECLINE vs REJECT
| Tiêu chí | DECLINE | REJECT |
|----------|---------|--------|
| **Domain** | Pharma-specific | General |
| **Use case** | Từ chối đơn thuốc | Từ chối yêu cầu chung |
| **Endpoint** | `/stock-pres/declined` | (Chưa có trong API) |
| **Có thể un-decline** | ✅ Có (`/un-declined`) | ❌ Không |

### 2. PUBLISH vs RELEASE
| Tiêu chí | PUBLISH | RELEASE |
|----------|---------|---------|
| **Domain** | Payment/Invoice | Paraclinical/Result |
| **Use case** | Phát hành hóa đơn | Phát hành kết quả xét nghiệm |
| **Endpoint** | `/fee/{id}/publish` | `/surgery-procedure/{id}/release-result` |
| **Đối tượng** | Hóa đơn điện tử | Kết quả xét nghiệm |

### 3. RETURN vs CANCEL
| Tiêu chí | RETURN | CANCEL |
|----------|--------|--------|
| **Ý nghĩa** | Hoàn trả (có thể có refund) | Hủy bỏ |
| **Use case** | Hoàn trả viện phí | Hủy lịch hẹn, hủy đơn |
| **Endpoint** | `/fee-return` | `/stock-transfer/{id}/cancel` |
| **Có thể refund** | ✅ Có | ❌ Không |

### 4. DISPENSE vs RELEASE
| Tiêu chí | DISPENSE | RELEASE |
|----------|----------|---------|
| **Domain** | Pharma | Paraclinical |
| **Use case** | Xuất thuốc từ kho | Phát hành kết quả |
| **Endpoint** | `/stock-pres/dispense` | `/surgery-procedure/{id}/release-result` |
| **Tác động** | Giảm tồn kho | Phát hành cho bệnh nhân |

---

## ✅ KẾT LUẬN

**Đã bổ sung 6 actions từ API thực tế:**
1. ✅ **SYNC** - Đồng bộ dữ liệu
2. ✅ **DISPENSE** - Xuất thuốc
3. ✅ **DECLINE** - Từ chối đơn thuốc
4. ✅ **PAY** - Thanh toán
5. ✅ **PUBLISH** - Phát hành hóa đơn
6. ✅ **RETURN** - Hoàn trả

**Tổng số actions: 25** (từ 19 → 25)

**Next steps:**
1. Sync các actions mới vào database (`sys_action`)
2. Review và cập nhật permissions cho các resource
3. Update documentation
4. Test các action mới trong các use case thực tế

