/**
 * CourseCraft - Midnight Academic Pro API Client, Sidebar Shell & Utilities
 */

const API_BASE = '/api';

// Current session manager
const Session = {
    getUser() {
        const data = localStorage.getItem('college_reg_user');
        if (!data) return null;
        try {
            return JSON.parse(data);
        } catch (e) {
            localStorage.removeItem('college_reg_user');
            return null;
        }
    },

    setUser(user) {
        localStorage.setItem('college_reg_user', JSON.stringify(user));
    },

    clear() {
        localStorage.removeItem('college_reg_user');
        localStorage.removeItem('college_reg_token');
    },

    isAdmin() {
        const user = this.getUser();
        return !!(user && (user.role === 'ADMIN' || user.studentId === 'ADMIN001'));
    },

    requireAuth() {
        const user = this.getUser();
        if (!user) {
            window.location.href = 'login.html';
            return null;
        }
        return user;
    },

    requireAdmin() {
        const user = this.requireAuth();
        if (!user) return null;
        if (!this.isAdmin()) {
            Toast.warning('Access denied: Administrator privileges required');
            setTimeout(() => {
                window.location.href = 'dashboard.html';
            }, 600);
            return null;
        }
        return user;
    }
};

// Modern Lucide-style SVG Icon Library
const Icons = {
    cap: `<svg class="svg-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M22 10v6M2 10l10-5 10 5-10 5z"/><path d="M6 12v5c3 3 9 3 12 0v-5"/></svg>`,
    dashboard: `<svg class="svg-icon-sm" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect width="7" height="9" x="3" y="3" rx="1"/><rect width="7" height="5" x="14" y="3" rx="1"/><rect width="7" height="9" x="14" y="12" rx="1"/><rect width="7" height="5" x="3" y="16" rx="1"/></svg>`,
    compass: `<svg class="svg-icon-sm" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><polygon points="16.24 7.76 14.12 14.12 7.76 16.24 9.88 9.88 16.24 7.76"/></svg>`,
    clipboardCheck: `<svg class="svg-icon-sm" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect width="8" height="4" x="8" y="2" rx="1" ry="1"/><path d="M16 4h2a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2h2"/><path d="m9 14 2 2 4-4"/></svg>`,
    bookOpen: `<svg class="svg-icon-sm" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M2 3h6a4 4 0 0 1 4 4v14a3 3 0 0 0-3-3H2z"/><path d="M22 3h-6a4 4 0 0 0-4 4v14a3 3 0 0 1 3-3h7z"/></svg>`,
    clock: `<svg class="svg-icon-sm" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/></svg>`,
    calendar: `<svg class="svg-icon-sm" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect width="18" height="18" x="3" y="4" rx="2" ry="2"/><line x1="16" x2="16" y1="2" y2="6"/><line x1="8" x2="8" y1="2" y2="6"/><line x1="3" x2="21" y1="10" y2="10"/></svg>`,
    user: `<svg class="svg-icon-sm" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M19 21v-2a4 4 0 0 0-4-4H9a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/></svg>`,
    settings: `<svg class="svg-icon-sm" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="3"/><path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1 0 2.83 2 2 0 0 1-2.83 0l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-2 2 2 2 0 0 1-2-2v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83 0 2 2 0 0 1 0-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1-2-2 2 2 0 0 1 2-2h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 0 1 0-2.83 2 2 0 0 1 2.83 0l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 2-2 2 2 0 0 1 2 2v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 0 1 2.83 0 2 2 0 0 1 0 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 2 2 2 2 0 0 1-2 2h-.09a1.65 1.65 0 0 0-1.51 1z"/></svg>`,
    bell: `<svg class="svg-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"/><path d="M13.73 21a2 2 0 0 1-3.46 0"/></svg>`,
    logout: `<svg class="svg-icon-sm" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/><polyline points="16 17 21 12 16 7"/><line x1="21" x2="9" y1="12" y2="12"/></svg>`,
    shield: `<svg class="svg-icon-sm" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/></svg>`,
    menu: `<svg class="svg-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><line x1="4" x2="20" y1="12" y2="12"/><line x1="4" x2="20" y1="6" y2="6"/><line x1="4" x2="20" y1="18" y2="18"/></svg>`,
    checkCircle: `<svg class="svg-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/></svg>`,
    alertCircle: `<svg class="svg-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><line x1="12" x2="12" y1="8" y2="12"/><line x1="12" x2="12.01" y1="16" y2="16"/></svg>`,
    infoCircle: `<svg class="svg-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><path d="M12 16v-4"/><path d="M12 8h.01"/></svg>`
};

// Shared Schedule Parser & Conflict Detector (Mon - Sat)
const ScheduleUtils = {
    parseSchedule(scheduleStr) {
        const lower = (scheduleStr || '').toLowerCase();
        const days = [];
        if (lower.includes('mon')) days.push('mon');
        if (lower.includes('tue')) days.push('tue');
        if (lower.includes('wed')) days.push('wed');
        if (lower.includes('thu')) days.push('thu');
        if (lower.includes('fri')) days.push('fri');
        if (lower.includes('sat')) days.push('sat');

        let slot = '0900';
        if (lower.includes('08:00') || lower.includes('8:00')) slot = '0800';
        else if (lower.includes('09:00') || lower.includes('9:00')) slot = '0900';
        else if (lower.includes('10:30')) slot = '1030';
        else if (lower.includes('11:00')) slot = '1100';
        else if (lower.includes('01:00') || lower.includes('1:00') || lower.includes('13:00')) slot = '0100';
        else if (lower.includes('02:00') || lower.includes('2:00') || lower.includes('14:00')) slot = '0230';
        else if (lower.includes('02:30') || lower.includes('2:30') || lower.includes('14:30')) slot = '0230';
        else if (lower.includes('03:30') || lower.includes('3:30') || lower.includes('15:30')) slot = '0330';

        return { days, slot };
    },

    findConflicts(course, existingCourses) {
        const target = this.parseSchedule(course.schedule);
        const conflicts = [];
        for (const other of existingCourses) {
            if (!other || other.id === course.id) continue;
            const otherParsed = this.parseSchedule(other.schedule);
            const sharedDays = target.days.filter(d => otherParsed.days.includes(d));
            if (sharedDays.length > 0 && target.slot === otherParsed.slot) {
                conflicts.push(other.courseCode);
            }
        }
        return conflicts;
    }
};

// UI Notification Toasts
const Toast = {
    show(message, type = 'info', duration = 4200) {
        let container = document.getElementById('toast-container');
        if (!container) {
            container = document.createElement('div');
            container.id = 'toast-container';
            container.className = 'toast-container';
            document.body.appendChild(container);
        }

        const toast = document.createElement('div');
        toast.className = `toast toast-${type}`;

        const iconMap = {
            success: { color: 'var(--success)', svg: Icons.checkCircle },
            danger:  { color: 'var(--danger)', svg: Icons.alertCircle },
            warning: { color: 'var(--warning)', svg: Icons.alertCircle },
            info:    { color: 'var(--accent-cyan)', svg: Icons.infoCircle }
        };
        const cfg = iconMap[type] || iconMap.info;

        toast.innerHTML = `
            <span style="color: ${cfg.color}; display: inline-flex; margin-top: 1px;">${cfg.svg}</span>
            <div class="toast-message">${message}</div>
            <button class="toast-close" title="Close" onclick="this.parentElement.remove()">&times;</button>
        `;

        container.appendChild(toast);

        setTimeout(() => {
            toast.classList.add('fade-out');
            setTimeout(() => toast.remove(), 300);
        }, duration);
    },

    success(msg) { this.show(msg, 'success'); },
    error(msg)   { this.show(msg, 'danger'); },
    warning(msg) { this.show(msg, 'warning'); },
    info(msg)    { this.show(msg, 'info'); }
};

function setButtonLoading(button, isLoading, normalText = 'Submit', loadingText = 'Processing...') {
    if (!button) return;
    if (isLoading) {
        button.disabled = true;
        button.dataset.originalText = button.innerHTML;
        button.innerHTML = `<span class="spinner"></span> <span>${loadingText}</span>`;
    } else {
        button.disabled = false;
        button.innerHTML = button.dataset.originalText || normalText;
    }
}

// REST API Service
const API = {
    async getHealth() {
        try {
            const resp = await fetch(`${API_BASE}/health`);
            return await resp.json();
        } catch (e) {
            return { success: false, message: 'Backend unreachable' };
        }
    },

    async login(identifier, password) {
        const resp = await fetch(`${API_BASE}/auth/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ identifier, password })
        });
        return await resp.json();
    },

    async register(studentData) {
        const resp = await fetch(`${API_BASE}/auth/register`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(studentData)
        });
        return await resp.json();
    },

    async getProfile(studentId) {
        const resp = await fetch(`${API_BASE}/auth/profile/${studentId}`);
        return await resp.json();
    },

    async updateProfile(studentId, profileData) {
        const resp = await fetch(`${API_BASE}/auth/profile/${studentId}`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(profileData)
        });
        return await resp.json();
    },

    async getAllCourses() {
        const resp = await fetch(`${API_BASE}/courses`);
        return await resp.json();
    },

    async getCourseByCode(courseCode) {
        const resp = await fetch(`${API_BASE}/courses/${encodeURIComponent(courseCode)}`);
        return await resp.json();
    },

    async getCoursePrerequisites(courseCode) {
        const resp = await fetch(`${API_BASE}/courses/${encodeURIComponent(courseCode)}/prerequisites`);
        return await resp.json();
    },

    async getCurriculumSequence() {
        const resp = await fetch(`${API_BASE}/courses/curriculum/sequence`);
        return await resp.json();
    },

    async createCourse(courseData) {
        const resp = await fetch(`${API_BASE}/courses`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(courseData)
        });
        return await resp.json();
    },

    async updateCourse(id, courseData) {
        const resp = await fetch(`${API_BASE}/courses/${id}`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(courseData)
        });
        return await resp.json();
    },

    async deleteCourse(id) {
        const resp = await fetch(`${API_BASE}/courses/${id}`, {
            method: 'DELETE'
        });
        return await resp.json();
    },

    async enroll(studentId, courseId) {
        const resp = await fetch(`${API_BASE}/registrations/enroll`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ studentId, courseId })
        });
        return await resp.json();
    },

    async cancelRegistration(studentId, courseId) {
        const resp = await fetch(`${API_BASE}/registrations/cancel?studentId=${studentId}&courseId=${courseId}`, {
            method: 'POST'
        });
        return await resp.json();
    },

    async getStudentRegistrations(studentId) {
        const resp = await fetch(`${API_BASE}/registrations/student/${studentId}`);
        return await resp.json();
    },

    async getNotifications(studentId) {
        const resp = await fetch(`${API_BASE}/notifications?studentId=${studentId}`);
        return await resp.json();
    },

    async getUnreadCount(studentId) {
        const resp = await fetch(`${API_BASE}/notifications/unread-count?studentId=${studentId}`);
        return await resp.json();
    },

    async markNotificationRead(id) {
        const resp = await fetch(`${API_BASE}/notifications/${id}/read`, {
            method: 'PUT'
        });
        return await resp.json();
    },

    async markAllNotificationsRead(studentId) {
        const resp = await fetch(`${API_BASE}/notifications/read-all?studentId=${studentId}`, {
            method: 'PUT'
        });
        return await resp.json();
    },

    async getAdminStats() {
        const resp = await fetch(`${API_BASE}/admin/stats`);
        return await resp.json();
    },

    async getAdminStudents() {
        const resp = await fetch(`${API_BASE}/admin/students`);
        return await resp.json();
    },

    async getAdminRegistrations() {
        const resp = await fetch(`${API_BASE}/admin/registrations`);
        return await resp.json();
    },

    async dropRegistrationByAdmin(id) {
        const resp = await fetch(`${API_BASE}/admin/registrations/${id}`, {
            method: 'DELETE'
        });
        return await resp.json();
    }
};

function toggleSidebar(forceState) {
    if (typeof forceState === 'boolean') {
        document.body.classList.toggle('sidebar-open', forceState);
    } else {
        document.body.classList.toggle('sidebar-open');
    }
}

/**
 * Renders the Midnight Academic Pro Sidebar + Topbar Shell around the page's <main>.
 */
function initHeader(activePage = '') {
    const user = Session.getUser();
    const isAdmin = Session.isAdmin();

    // Support both legacy <header class="app-header"> placeholder and existing shell
    const legacyHeader = document.querySelector('.app-header');
    const mainEl = document.querySelector('main.main-wrapper');

    const pageTitles = {
        dashboard: 'Student Dashboard',
        courses: 'Browse Courses',
        register: 'Course Registration',
        'my-courses': 'My Courses',
        timetable: 'Weekly Timetable',
        calendar: 'Academic Calendar',
        notifications: 'Notifications',
        profile: 'Student Profile',
        settings: 'Account Settings',
        admin: 'Administrator Portal'
    };

    if (legacyHeader && mainEl && !document.getElementById('app-sidebar')) {
        document.body.classList.add('portal-shell');

        const urlParams = new URLSearchParams(window.location.search);
        let resolvedActive = activePage;
        if (activePage === 'courses' && urlParams.get('mode') === 'register') resolvedActive = 'register';
        if (activePage === 'timetable' && urlParams.get('tab') === 'calendar') resolvedActive = 'calendar';
        if (activePage === 'profile' && window.location.hash === '#settings') resolvedActive = 'settings';

        const initial = user ? (user.fullName || 'S').charAt(0).toUpperCase() : 'S';
        const roleLabel = isAdmin ? 'Administrator' : `Semester ${user?.semester || 1}`;

        const sidebarLinks = [
            { section: 'Academic' },
            { id: 'dashboard', href: 'dashboard.html', label: 'Dashboard', icon: Icons.dashboard },
            { id: 'courses', href: 'courses.html', label: 'Browse Courses', icon: Icons.compass },
            { id: 'register', href: 'courses.html?mode=register', label: 'Course Registration', icon: Icons.clipboardCheck },
            { id: 'my-courses', href: 'my-courses.html', label: 'My Courses', icon: Icons.bookOpen },
            { section: 'Schedule' },
            { id: 'timetable', href: 'timetable.html', label: 'Timetable', icon: Icons.clock },
            { id: 'calendar', href: 'timetable.html?tab=calendar', label: 'Academic Calendar', icon: Icons.calendar },
            { section: 'Account' },
            { id: 'profile', href: 'profile.html', label: 'Student Profile', icon: Icons.user },
            { id: 'settings', href: 'profile.html#settings', label: 'Settings', icon: Icons.settings }
        ];

        if (isAdmin) {
            sidebarLinks.push({ section: 'Administration' });
            sidebarLinks.push({ id: 'admin', href: 'admin.html', label: 'Admin Console', icon: Icons.shield });
        }

        const sidebarHtml = `
            <div class="sidebar-backdrop" onclick="toggleSidebar(false)"></div>
            <aside class="app-sidebar" id="app-sidebar">
                <a href="dashboard.html" class="sidebar-brand">
                    <div class="brand-icon">${Icons.cap}</div>
                    <div>
                        <div class="brand-title">CourseCraft</div>
                        <div class="brand-subtitle">Midnight Pro</div>
                    </div>
                </a>

                <nav class="sidebar-nav" aria-label="Main navigation">
                    ${sidebarLinks.map(item => {
                        if (item.section) {
                            return `<div class="sidebar-section-label">${item.section}</div>`;
                        }
                        return `
                            <a href="${item.href}" class="sidebar-link ${item.id === resolvedActive ? 'active' : ''}" data-page="${item.id}">
                                ${item.icon}<span>${item.label}</span>
                            </a>
                        `;
                    }).join('')}
                </nav>

                <div class="sidebar-footer">
                    ${user ? `
                        <a href="${isAdmin ? 'admin.html' : 'profile.html'}" class="sidebar-user-card">
                            <div class="user-avatar-circle">${initial}</div>
                            <div style="min-width: 0;">
                                <div style="font-size: 0.84rem; font-weight: 700; color: var(--text-primary); white-space: nowrap; overflow: hidden; text-overflow: ellipsis;">${user.fullName}</div>
                                <div style="font-size: 0.72rem; color: var(--text-secondary);">${user.studentId} &bull; ${roleLabel}</div>
                            </div>
                        </a>
                    ` : ''}
                    <button type="button" class="sidebar-link sidebar-link-danger" onclick="logout()">
                        ${Icons.logout}<span>Logout</span>
                    </button>
                </div>
            </aside>
        `;

        const topbarHtml = `
            <header class="portal-topbar">
                <div class="topbar-left">
                    <button type="button" class="mobile-menu-btn" onclick="toggleSidebar()" aria-label="Toggle navigation">
                        ${Icons.menu}
                    </button>
                    <div class="topbar-breadcrumb">
                        <span class="muted">CourseCraft</span>
                        <span class="muted">/</span>
                        <span id="topbar-page-title">${pageTitles[resolvedActive] || 'Portal'}</span>
                    </div>
                </div>
                <div class="topbar-right">
                    <span id="health-badge" class="header-health-pill" title="Server Status">
                        <span class="status-dot status-dot-active"></span> Live
                    </span>
                    <a href="notifications.html" class="notification-nav-btn" title="Notifications" id="nav-notif-btn">
                        ${Icons.bell}
                        <span id="nav-notif-badge" class="notif-badge" style="display: none;">0</span>
                    </a>
                </div>
            </header>
        `;

        const mainArea = document.createElement('div');
        mainArea.className = 'portal-main-area';
        mainArea.innerHTML = topbarHtml;

        // Replace legacy header and wrap mainEl
        legacyHeader.insertAdjacentHTML('beforebegin', sidebarHtml);
        legacyHeader.remove();
        mainEl.parentNode.insertBefore(mainArea, mainEl);
        mainArea.appendChild(mainEl);
    }

    // Load unread notifications badge
    if (user && !isAdmin && user.id) {
        API.getUnreadCount(user.id).then(res => {
            if (res.success && res.data?.count > 0) {
                const badge = document.getElementById('nav-notif-badge');
                if (badge) {
                    badge.innerText = res.data.count > 9 ? '9+' : res.data.count;
                    badge.style.display = 'inline-flex';
                }
            }
        }).catch(() => {});
    }

    // Backend health dot
    API.getHealth().then(res => {
        const badge = document.getElementById('health-badge');
        if (!badge) return;
        if (res.success) {
            const db = res.data?.database || 'Connected';
            badge.title = `System Online • ${db}`;
            badge.innerHTML = `<span class="status-dot status-dot-active"></span> Online`;
        } else {
            badge.title = 'Server Offline';
            badge.innerHTML = `<span class="status-dot" style="background:var(--danger);"></span> Offline`;
            badge.style.color = '#FCA5A5';
        }
    });
}

function logout() {
    Session.clear();
    Toast.info('Signed out of CourseCraft');
    setTimeout(() => {
        window.location.href = 'login.html';
    }, 350);
}
