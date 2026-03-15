/* apartments.js - Xử lý AJAX cho Quản lý căn hộ */

document.addEventListener('DOMContentLoaded', function() {
    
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
            .then(res => res.json())
            .then(res => {
                if (res.message.includes('thành công')) {
                    Swal.fire('Thành công', res.message, 'success').then(() => location.reload());
                } else {
                    Swal.fire('Lỗi', res.message, 'error');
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
            .then(res => res.json())
            .then(res => {
                if (res.message.includes('thành công')) {
                    Swal.fire('Thành công', res.message, 'success').then(() => location.reload());
                } else {
                    Swal.fire('Lỗi', res.message, 'error');
                }
            })
            .catch(err => Swal.fire('Lỗi', 'Không thể kết nối máy chủ', 'error'));
        });
    }
});

// Mở modal sửa và đổ dữ liệu
function editApartment(id, room, floor, area, status) {
    document.getElementById('editId').value = id;
    document.getElementById('editRoomNumber').value = room;
    document.getElementById('editFloor').value = floor;
    document.getElementById('editArea').value = area;
    document.getElementById('editStatus').value = status;
    
    const modal = new bootstrap.Modal(document.getElementById('editApartmentModal'));
    modal.show();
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
            .then(res => res.json())
            .then(res => {
                if (res.message.includes('thành công')) {
                    Swal.fire('Đã xóa!', res.message, 'success').then(() => location.reload());
                } else {
                    Swal.fire('Thất bại', res.message, 'error');
                }
            })
            .catch(err => Swal.fire('Lỗi', 'Không thể kết nối máy chủ', 'error'));
        }
    });
}
