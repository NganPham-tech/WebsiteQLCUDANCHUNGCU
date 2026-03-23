/* apartments.js - Xử lý AJAX cho Quản lý căn hộ
 *
 * Lỗi nghiệp vụ (400): GlobalExceptionHandler trả JSON { "message": "...", "error": "BUSINESS_RULE" }.
 * Đọc body.message hiển thị SweetAlert2 (xử lý bên dưới).
 *
 * Thymeleaf (không Ajax): dùng th:errors hoặc th:if="${error}" trên trang + redirectAttributes.addFlashAttribute("error", msg).
 */

let currentPage = 0;

function parseApiJson(res) {
    return res.json().catch(function () { return {}; });
}

function showApiResult(res, body, successTitle) {
    if (res.ok) {
        Swal.fire(successTitle || 'Thành công', body.message || 'OK', 'success');
        return true;
    }
    var msg = (body && body.message) ? body.message : ('HTTP ' + res.status);
    Swal.fire('Lỗi', msg, 'error');
    return false;
}
let currentSearch = '';
let currentBuilding = '';

document.addEventListener('DOMContentLoaded', function() {
    
    // Khởi tạo trang ban đầu
    const searchInput = document.getElementById('searchInput');
    const buildingFilter = document.getElementById('buildingFilter');
    
    if (searchInput) currentSearch = searchInput.value;
    if (buildingFilter) currentBuilding = buildingFilter.value;

    // Sự kiện tìm kiếm thời gian thực
    if (searchInput) {
        searchInput.addEventListener('input', function() {
            currentSearch = this.value;
            currentPage = 0;
            loadApartments();
        });
    }

    // Sự kiện lọc theo tòa
    if (buildingFilter) {
        buildingFilter.addEventListener('change', function() {
            currentBuilding = this.value;
            currentPage = 0;
            loadApartments();
        });
    }

    // Form Thêm mới
    const addForm = document.getElementById('addApartmentForm');
    if (addForm) {
        addForm.addEventListener('submit', function(e) {
            e.preventDefault();
            const formData = new FormData(addForm);
            const data = Object.fromEntries(formData.entries());
            
            var payload = {
                roomNumber: (data.roomNumber || '').trim(),
                floor: parseInt(data.floor, 10),
                area: parseFloat(data.area)
            };
            fetch('/admin/apartments/add', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            })
            .then(function (res) { return parseApiJson(res).then(function (body) { return { res: res, body: body }; }); })
            .then(function (x) {
                if (showApiResult(x.res, x.body, 'Thành công')) {
                    bootstrap.Modal.getInstance(document.getElementById('addApartmentModal')).hide();
                    addForm.reset();
                    loadApartments();
                }
            })
            .catch(function () { Swal.fire('Lỗi', 'Không thể kết nối máy chủ', 'error'); });
        });
    }

    // Form Cập nhật
    const editForm = document.getElementById('editApartmentForm');
    if (editForm) {
        editForm.addEventListener('submit', function(e) {
            e.preventDefault();
            const formData = new FormData(editForm);
            const raw = Object.fromEntries(formData.entries());
            const id = document.getElementById('editId').value;
            var payload = {
                roomNumber: (raw.roomNumber || '').trim(),
                floor: parseInt(raw.floor, 10),
                area: parseFloat(raw.area),
                status: raw.status
            };

            fetch('/admin/apartments/update/' + id, {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            })
            .then(function (res) { return parseApiJson(res).then(function (body) { return { res: res, body: body }; }); })
            .then(function (x) {
                if (showApiResult(x.res, x.body, 'Thành công')) {
                    bootstrap.Modal.getInstance(document.getElementById('editApartmentModal')).hide();
                    loadApartments();
                }
            })
            .catch(function () { Swal.fire('Lỗi', 'Không thể kết nối máy chủ', 'error'); });
        });
    }
});

// Hàm tải danh sách căn hộ qua AJAX
function loadApartments() {
    const url = `/admin/apartments/search?keyword=${encodeURIComponent(currentSearch)}&building=${encodeURIComponent(currentBuilding)}&page=${currentPage}&size=10`;
    
    fetch(url)
    .then(res => res.json())
    .then(data => {
        renderTable(data.content);
        renderPagination(data);
    })
    .catch(err => console.error('Error loading apartments:', err));
}

// Render bảng dữ liệu
function renderTable(apartments) {
    const tbody = document.getElementById('apartmentTableBody');
    if (!tbody) return;
    
    if (apartments.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="6" class="text-center py-5 text-muted">
                    <i class="fas fa-building fa-3x mb-3 d-block opacity-25"></i>
                    Không tìm thấy căn hộ nào khớp với bộ lọc.
                </td>
            </tr>
        `;
        return;
    }
    
    tbody.innerHTML = apartments.map(apt => `
        <tr>
            <td class="px-4">${apt.id}</td>
            <td class="fw-bold">${apt.roomNumber}</td>
            <td>${apt.floor}</td>
            <td>${apt.area}</td>
            <td>
                <span class="status-badge ${apt.status === 'EMPTY' ? 'status-empty' : 'status-occupied'}">
                    ${apt.status === 'EMPTY' ? 'Còn trống' : 'Đã có người'}
                </span>
            </td>
            <td class="text-center">
                <div class="d-flex justify-content-center gap-2">
                    <button class="btn btn-sm btn-outline-primary" 
                            data-id="${apt.id}"
                            data-room="${apt.roomNumber}"
                            data-floor="${apt.floor}"
                            data-area="${apt.area}"
                            data-status="${apt.status}"
                            onclick="prepareEdit(this)">
                        <i class="fas fa-edit"></i>
                    </button>
                    <button class="btn btn-sm btn-outline-danger" onclick="deleteApartment(${apt.id})">
                        <i class="fas fa-trash"></i>
                    </button>
                </div>
            </td>
        </tr>
    `).join('');
}

// Render phân trang
function renderPagination(data) {
    const container = document.getElementById('paginationContainer');
    if (!container) return;
    
    if (data.totalPages <= 0) {
        container.style.display = 'none';
        return;
    }
    
    container.style.display = 'flex';
    container.innerHTML = `
        <div class="text-muted small">
            Trang <span class="fw-bold text-dark">${data.number + 1}</span> / <span>${data.totalPages}</span>
        </div>
        <nav>
            <ul class="pagination pagination-sm mb-0 shadow-sm">
                <li class="page-item ${data.first ? 'disabled' : ''}">
                    <a href="javascript:void(0)" class="page-link" onclick="changePage(${data.number - 1})">
                        <i class="fas fa-chevron-left"></i>
                    </a>
                </li>
                <li class="page-item ${data.last ? 'disabled' : ''}">
                    <a href="javascript:void(0)" class="page-link" onclick="changePage(${data.number + 1})">
                        <i class="fas fa-chevron-right"></i>
                    </a>
                </li>
            </ul>
        </nav>
    `;
}

// Chuyển trang
function changePage(page) {
    if (page < 0) return;
    currentPage = page;
    loadApartments();
}

// Mở modal sửa và đổ dữ liệu
function editApartment(id, room, floor, area, status) {
    document.getElementById('editId').value = id;
    document.getElementById('editRoomNumber').value = room;
    document.getElementById('editFloor').value = floor;
    document.getElementById('editArea').value = area;
    document.getElementById('editStatus').value = status;
    
    const editModal = new bootstrap.Modal(document.getElementById('editApartmentModal'));
    editModal.show();
}

// Xử lý nút Edit
function prepareEdit(btn) {
    const data = btn.dataset;
    editApartment(data.id, data.room, data.floor, data.area, data.status);
}

// Xóa căn hộ
function deleteApartment(id) {
    Swal.fire({
        title: 'Xác nhận xóa?',
        text: "Bạn không thể hoàn tác hành động này!",
        icon: 'warning',
        showCancelButton: true,
        confirmButtonColor: '#EB5757',
        cancelButtonColor: '#7F8C8D',
        confirmButtonText: 'Xóa ngay',
        cancelButtonText: 'Hủy'
    }).then((result) => {
        if (result.isConfirmed) {
            fetch('/admin/apartments/delete/' + id, {
                method: 'DELETE'
            })
            .then(function (res) { return parseApiJson(res).then(function (body) { return { res: res, body: body }; }); })
            .then(function (x) {
                if (x.res.ok) {
                    Swal.fire('Đã xóa!', x.body.message || 'OK', 'success');
                    loadApartments();
                } else {
                    Swal.fire('Thất bại', (x.body && x.body.message) ? x.body.message : 'Lỗi', 'error');
                }
            })
            .catch(function () { Swal.fire('Lỗi', 'Không thể kết nối máy chủ', 'error'); });
        }
    });
}

// Nút tìm kiếm (nếu cần nhấn nút thay vì real-time)
function searchApartments() {
    currentSearch = document.getElementById('searchInput').value;
    currentBuilding = document.getElementById('buildingFilter').value;
    currentPage = 0;
    loadApartments();
}
