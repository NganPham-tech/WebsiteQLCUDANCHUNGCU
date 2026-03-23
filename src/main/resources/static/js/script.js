// script.js - Xử lý tương tác cho website

document.addEventListener('DOMContentLoaded', function() {
    
    const hamburger = document.getElementById('hamburger');
    const navMenu = document.getElementById('navMenu');
    
    if (hamburger && navMenu) {
        hamburger.addEventListener('click', function() {
            hamburger.classList.toggle('active');
            navMenu.classList.toggle('active');
            
            // Animation cho hamburger
            const spans = hamburger.querySelectorAll('span');
            if (hamburger.classList.contains('active')) {
                spans[0].style.transform = 'rotate(45deg) translate(5px, 5px)';
                spans[1].style.opacity = '0';
                spans[2].style.transform = 'rotate(-45deg) translate(7px, -7px)';
            } else {
                spans[0].style.transform = 'none';
                spans[1].style.opacity = '1';
                spans[2].style.transform = 'none';
            }
        });
    }

    // ===== SMOOTH SCROLL =====
    document.querySelectorAll('a[href^="#"]').forEach(anchor => {
        anchor.addEventListener('click', function(e) {
            const href = this.getAttribute('href');
            
            if (href !== '#') {
                e.preventDefault();
                
                const target = document.querySelector(href);
                if (target) {
                    target.scrollIntoView({
                        behavior: 'smooth',
                        block: 'start'
                    });
                    
                    // Close mobile menu after click
                    if (navMenu && navMenu.classList.contains('active')) {
                        hamburger.click();
                    }
                }
            }
        });
    });

    // ===== COUNTER ANIMATION =====
    const counters = document.querySelectorAll('.counter');
    const speed = 200;

    const startCounter = (counter) => {
        const updateCount = () => {
            const target = parseInt(counter.getAttribute('data-target'));
            const count = parseInt(counter.innerText);
            
            const increment = Math.trunc(target / speed);
            
            if (count < target) {
                counter.innerText = count + increment;
                setTimeout(updateCount, 1);
            } else {
                counter.innerText = target;
            }
        };
        
        updateCount();
    };

    // Intersection Observer cho counters
    const observerOptions = {
        threshold: 0.5,
        rootMargin: '0px'
    };

    const counterObserver = new IntersectionObserver((entries) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                startCounter(entry.target);
                counterObserver.unobserve(entry.target);
            }
        });
    }, observerOptions);

    counters.forEach(counter => {
        counterObserver.observe(counter);
    });

    // ===== REGISTRATION FORM =====
    const registerForm = document.getElementById('registerForm');
    
    if (registerForm) {
        registerForm.addEventListener('submit', function(e) {
            e.preventDefault();
            
            // Lấy giá trị từ form
            const fullName = document.getElementById('fullName').value;
            const phone = document.getElementById('phone').value;
            const identityCard = document.getElementById('identityCard').value;
            const roomNumber = document.getElementById('roomNumber').value;
            const password = document.getElementById('password').value;
            const confirmPassword = document.getElementById('confirmPassword').value;
            const agreeTerms = document.getElementById('agreeTerms').checked;
            
            // Validate form
            if (!fullName || !phone || !identityCard || !roomNumber || !password || !confirmPassword) {
                showToast('Vui lòng điền đầy đủ thông tin!', 'error');
                return;
            }
            
            if (password.length < 8) {
                showToast('Mật khẩu phải có ít nhất 8 ký tự!', 'error');
                return;
            }
            
            if (password !== confirmPassword) {
                showToast('Mật khẩu xác nhận không khớp!', 'error');
                return;
            }
            
            if (!agreeTerms) {
                showToast('Vui lòng đồng ý với điều khoản dịch vụ!', 'error');
                return;
            }
            
            // Validate số điện thoại (Việt Nam)
            const phoneRegex = /(84|0[3|5|7|8|9])+([0-9]{8})\b/;
            if (!phoneRegex.test(phone)) {
                showToast('Số điện thoại không hợp lệ!', 'error');
                return;
            }
            
            // Validate CCCD (9 hoặc 12 số)
            const idRegex = /^\d{9}$|^\d{12}$/;
            if (!idRegex.test(identityCard)) {
                showToast('Số CCCD không hợp lệ (9 hoặc 12 số)!', 'error');
                return;
            }
            
            // Simulate API call
            showToast('Đang xử lý đăng ký...', 'info');
            
            setTimeout(() => {
                // Hiển thị thông báo thành công
                showToast('Đăng ký thành công! Vui lòng chờ admin duyệt.', 'success');
                registerForm.reset();
                
                // Scroll lên đầu trang
                window.scrollTo({
                    top: 0,
                    behavior: 'smooth'
                });
            }, 2000);
        });
    }

    // ===== LOGIN FORM =====
    const loginForm = document.getElementById('loginForm');
    
    if (loginForm) {
        loginForm.addEventListener('submit', function(e) {
            e.preventDefault();
            
            const username = document.getElementById('loginUsername').value;
            const password = document.getElementById('loginPassword').value;
            
            if (!username || !password) {
                showToast('Vui lòng nhập đầy đủ thông tin!', 'error');
                return;
            }
            
            // Validate số điện thoại
            const phoneRegex = /(84|0[3|5|7|8|9])+([0-9]{8})\b/;
            if (!phoneRegex.test(username)) {
                showToast('Số điện thoại không hợp lệ!', 'error');
                return;
            }
            
            showToast('Đang đăng nhập...', 'info');
            
            setTimeout(() => {
                // Đóng modal và hiển thị thông báo
                modal.classList.remove('active');
                document.body.style.overflow = '';
                showToast('Đăng nhập thành công!', 'success');
            }, 1500);
        });
    }

    // ===== TOAST NOTIFICATION =====
    const toast = document.getElementById('toast');
    let toastTimeout;
    
    function showToast(message, type = 'success') {
        if (!toast) return;
        
        // Clear previous timeout
        if (toastTimeout) {
            clearTimeout(toastTimeout);
        }
        
        // Set icon and message
        const icon = toast.querySelector('.toast-icon i');
        const messageEl = toast.querySelector('.toast-message');
        
        if (type === 'success') {
            icon.className = 'fas fa-check-circle';
            toast.className = 'toast show success';
        } else if (type === 'error') {
            icon.className = 'fas fa-exclamation-circle';
            toast.className = 'toast show error';
        } else {
            icon.className = 'fas fa-info-circle';
            toast.className = 'toast show';
        }
        
        messageEl.textContent = message;
        
        // Show toast
        toast.classList.add('show');
        
        // Auto hide after 3 seconds
        toastTimeout = setTimeout(() => {
            toast.classList.remove('show');
        }, 3000);
    }

    // ===== ANIMATION ON SCROLL =====
    const animateOnScroll = () => {
        const elements = document.querySelectorAll('.feature-card, .service-card, .testimonial-card, .benefit-item');
        
        const scrollObserver = new IntersectionObserver((entries) => {
            entries.forEach(entry => {
                if (entry.isIntersecting) {
                    entry.target.style.opacity = '1';
                    entry.target.style.transform = 'translateY(0)';
                }
            });
        }, {
            threshold: 0.2,
            rootMargin: '0px'
        });
        
        elements.forEach(element => {
            element.style.opacity = '0';
            element.style.transform = 'translateY(30px)';
            element.style.transition = 'opacity 0.6s ease, transform 0.6s ease';
            scrollObserver.observe(element);
        });
    };
    
    animateOnScroll();

    // ===== STICKY HEADER =====
    const header = document.querySelector('.header');
    let lastScroll = 0;
    
    window.addEventListener('scroll', () => {
        const currentScroll = window.pageYOffset;
        
        if (currentScroll <= 0) {
            header.style.boxShadow = 'var(--shadow-sm)';
            return;
        }
        
        if (currentScroll > lastScroll && currentScroll > 100) {
            // Scrolling down
            header.style.transform = 'translateY(-100%)';
        } else {
            // Scrolling up
            header.style.transform = 'translateY(0)';
            header.style.boxShadow = 'var(--shadow)';
        }
        
        lastScroll = currentScroll;
    });

    // ===== BACK TO TOP BUTTON =====
    const backToTop = document.createElement('button');
    backToTop.innerHTML = '<i class="fas fa-arrow-up"></i>';
    backToTop.style.cssText = `
        position: fixed;
        bottom: 30px;
        right: 30px;
        width: 50px;
        height: 50px;
        border-radius: 50%;
        background: linear-gradient(135deg, var(--primary-color), var(--primary-light));
        color: white;
        border: none;
        cursor: pointer;
        display: none;
        align-items: center;
        justify-content: center;
        font-size: 20px;
        box-shadow: var(--shadow);
        transition: var(--transition);
        z-index: 999;
    `;
    
    backToTop.addEventListener('mouseenter', () => {
        backToTop.style.transform = 'translateY(-5px)';
        backToTop.style.boxShadow = 'var(--shadow-lg)';
    });
    
    backToTop.addEventListener('mouseleave', () => {
        backToTop.style.transform = 'translateY(0)';
        backToTop.style.boxShadow = 'var(--shadow)';
    });
    
    document.body.appendChild(backToTop);
    
    window.addEventListener('scroll', () => {
        if (window.pageYOffset > 300) {
            backToTop.style.display = 'flex';
        } else {
            backToTop.style.display = 'none';
        }
    });
    
    backToTop.addEventListener('click', () => {
        window.scrollTo({
            top: 0,
            behavior: 'smooth'
        });
    });

    // ===== FORM INPUT VALIDATION =====
    const validateInput = (input) => {
        input.addEventListener('blur', function() {
            if (this.value.trim() === '') {
                this.style.borderColor = 'var(--danger-color)';
            } else {
                this.style.borderColor = 'var(--success-color)';
            }
        });
        
        input.addEventListener('focus', function() {
            this.style.borderColor = 'var(--primary-color)';
        });
    };
    
    document.querySelectorAll('.form-control').forEach(input => {
        validateInput(input);
    });

    // ===== PRELOADER =====
    const preloader = document.createElement('div');
    preloader.className = 'preloader';
    preloader.style.cssText = `
        position: fixed;
        top: 0;
        left: 0;
        width: 100%;
        height: 100%;
        background: var(--white);
        display: flex;
        align-items: center;
        justify-content: center;
        z-index: 9999;
        transition: opacity 0.5s ease;
    `;
    
    preloader.innerHTML = `
        <div class="spinner"></div>
    `;
    
    document.body.appendChild(preloader);
    
    window.addEventListener('load', () => {
        setTimeout(() => {
            preloader.style.opacity = '0';
            setTimeout(() => {
                preloader.remove();
            }, 500);
        }, 500);
    });

    // ===== LAZY LOADING IMAGES =====
    const images = document.querySelectorAll('img[data-src]');
    const imageObserver = new IntersectionObserver((entries) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                const img = entry.target;
                img.src = img.dataset.src;
                img.removeAttribute('data-src');
                imageObserver.unobserve(img);
            }
        });
    });
    
    images.forEach(img => imageObserver.observe(img));

    // ===== DARK MODE TOGGLE (Optional) =====
    const darkModeToggle = document.createElement('button');
    darkModeToggle.innerHTML = '<i class="fas fa-moon"></i>';
    darkModeToggle.style.cssText = `
        position: fixed;
        bottom: 90px;
        right: 30px;
        width: 50px;
        height: 50px;
        border-radius: 50%;
        background: var(--dark-color);
        color: white;
        border: none;
        cursor: pointer;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 20px;
        box-shadow: var(--shadow);
        transition: var(--transition);
        z-index: 999;
    `;
    
    document.body.appendChild(darkModeToggle);
    
    let isDarkMode = false;
    
    darkModeToggle.addEventListener('click', () => {
        isDarkMode = !isDarkMode;
        
        if (isDarkMode) {
            document.documentElement.style.setProperty('--bg-light', '#1a1a1a');
            document.documentElement.style.setProperty('--white', '#2d2d2d');
            document.documentElement.style.setProperty('--dark-color', '#ffffff');
            document.documentElement.style.setProperty('--gray-color', '#cccccc');
            document.documentElement.style.setProperty('--light-gray', '#404040');
            darkModeToggle.innerHTML = '<i class="fas fa-sun"></i>';
        } else {
            document.documentElement.style.setProperty('--bg-light', '#F8FAFD');
            document.documentElement.style.setProperty('--white', '#FFFFFF');
            document.documentElement.style.setProperty('--dark-color', '#2D3E50');
            document.documentElement.style.setProperty('--gray-color', '#7F8C8D');
            document.documentElement.style.setProperty('--light-gray', '#ECF0F1');
            darkModeToggle.innerHTML = '<i class="fas fa-moon"></i>';
        }
    });
});