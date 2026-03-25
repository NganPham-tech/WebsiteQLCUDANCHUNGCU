/* apartments.js - Xử lý AJAX cho Quản lý căn hộ */

let currentPage = 0;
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
            
            fetch('/admin/apartments/add', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(data)
            })
            .then(res => res.json().then(data => ({status: res.status, body: data})))
            .then(res => {
                if (res.status === 200) {
                    Swal.fire('Thành công', res.body.message, 'success');
                    bootstrap.Modal.getInstance(document.getElementById('addApartmentModal')).hide();
                    addForm.reset();
                    loadApartments();
                } else {
                    Swal.fire('Lỗi', res.body.message, 'error');
                }
            })
            .catch(err => Swal.fire('Lỗi', 'Không thể kết nối máy chủ', 'error'));
        });
    }

    // Form Cập nhật
    const editForm = document.getElementById('editApartmentForm');
    if (editForm) {
        editForm.addEventListener('submit', function(e) {
            e.preventDefault();
            const formData = new FormData(editForm);
            const data = Object.fromEntries(formData.entries());
            const id = document.getElementById('editId').value;
            
            fetch('/admin/apartments/update/' + id, {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(data)
            })
            .then(res => res.json().then(data => ({status: res.status, body: data})))
            .then(res => {
                if (res.status === 200) {
                    Swal.fire('Thành công', res.body.message, 'success');
                    bootstrap.Modal.getInstance(document.getElementById('editApartmentModal')).hide();
                    loadApartments();
                } else {
                    Swal.fire('Lỗi', res.body.message, 'error');
                }
            })
            .catch(err => Swal.fire('Lỗi', 'Không thể kết nối máy chủ', 'error'));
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
        <tr data-id="${apt.id}">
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
            .then(res => res.json().then(data => ({status: res.status, body: data})))
            .then(res => {
                if (res.status === 200) {
                    Swal.fire('Đã xóa!', res.body.message, 'success');
                    loadApartments();
                } else {
                    Swal.fire('Thất bại', res.body.message, 'error');
                }
            })
            .catch(err => Swal.fire('Lỗi', 'Không thể kết nối máy chủ', 'error'));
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
// Context Menu Support
document.addEventListener('DOMContentLoaded', function() {
    const menu = document.createElement('ul');
    menu.className = 'context-menu';
    menu.innerHTML = `
        <li onclick="handleContextAction('edit')"><i class="fas fa-edit"></i> Chỉnh sửa</li>
        <li onclick="handleContextAction('delete')" class="text-danger"><i class="fas fa-trash"></i> Xóa căn hộ</li>
    `;
    document.body.appendChild(menu);

    let activeAptId = null;
    let activeAptData = null;

    document.addEventListener('contextmenu', function(e) {
        const tr = e.target.closest('tr[data-id]');
        if (tr) {
            e.preventDefault();
            activeAptId = tr.dataset.id;
            activeAptData = tr.querySelector('button[data-id]').dataset;
            
            menu.style.display = 'block';
            menu.style.left = e.pageX + 'px';
            menu.style.top = e.pageY + 'px';
        } else {
            menu.style.display = 'none';
        }
    });

    document.addEventListener('click', () => menu.style.display = 'none');

    window.handleContextAction = function(action) {
        if (action === 'edit') {
            editApartment(activeAptData.id, activeAptData.room, activeAptData.floor, activeAptData.area, activeAptData.status);
        } else if (action === 'delete') {
            deleteApartment(activeAptId);
        }
    }
});
