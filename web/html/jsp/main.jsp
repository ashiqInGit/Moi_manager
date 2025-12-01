<%@page import="org.json.JSONObject"%>
<%
JSONObject userData = (JSONObject) request.getAttribute("userData");
%>

<script>
var userRole = <%= userData.optInt("role", 3)%>;
</script>

<div>
    <nav class="navbar" id="navbar">
        <div class="nav-container">

            <div class="logo">
                <div class="logo-icon">
                    <img src="../assets/images/dummuylogo.png" alt="Smart Moi"/>
                </div>
            </div>

            <div class="user-profile">
                <div class="user-info">
                    <div class="name"><%= userData.optString("name")%></div>
                    <div class="role"><%= userData.optString("role_name")%></div>
                </div>
            </div>
        </div>
    </nav>

    <!-- Main Container -->
    <p> <%= userData%></p>
    <div class="main-container">
        <!-- Sidebar -->
        <div class="sidebar">
            <div class="nav-item active" data-module="dashboard" id="nav-button-dashboard" onclick="openDashboardModule()" >
                <svg fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6"></path>
                </svg>
                Dashboard
            </div>
            <div class="nav-item" data-module="users" id="nav-button-users" onclick="openUsersModule()">
                <svg fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4.354a4 4 0 110 5.292M15 21H3v-1a6 6 0 0112 0v1zm0 0h6v-1a6 6 0 00-9-5.197M13 7a4 4 0 11-8 0 4 4 0 018 0z"></path>
                </svg>
                Users
            </div>
            <div class="nav-item" data-module="events" id="nav-button-events" onclick="openEventsModule()">
                <svg fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z"></path>
                </svg>
                Events
            </div>
        </div>

        <!-- Content Area -->
        <div class="content">
            <!-- Dashboard View -->
            <div id="dashboard-view" class="module-view">
                <div class="content-header">
                    <h1>Dummy DATA - Work in progress...</h2>
                    <h2>Dashboard</h2>
                    <div style="font-size: 0.875rem; color: #6b7280;">Last updated: Just now</div>
                </div>
            </div>

            <!-- Users View -->
            <div id="users-view" class="module-view hidden">
                <div class="content-header">
                    <h2>User Management</h2>
                    <% if (userData.optInt("role", 3) == 1) { %>
                        <button class="btn-primary" onclick="addUser()">
                            <svg width="20" height="20" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4"></path>
                            </svg>
                            Add User
                        </button>
                    <% } %>
                </div>


                <div class="table-wrapper">
                    <table>
                        <thead>
                            <tr>
                                <th>Name</th>
                                <th>Role</th>
                                <th>Email</th>
                                <th>Phone</th>
                                <% if (userData.optInt("role", 3) == 1) { %>
                                    <th>Actions</th>
                                <% } %>
                            </tr>
                    </thead>
                    <tbody id="users-table">
                    </tbody>
                    </table>
                </div>
            </div>



            <!-- Events & MOI View -->
            <div id="events-view" class="module-view hidden">
                <div class="content-header">
                    <h2>Events & MOI Management</h2>
                    <button class="btn-primary" onclick="openAddEventModal()">
                        <svg width="20" height="20" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4"></path>
                        </svg>
                        Create Event
                    </button>
                </div>

                <div class="events-layout">
                    <!-- Events List Panel -->
                    <div class="events-list-panel">
                        <div class="events-list-header">
                            <h3>Events</h3>
                        </div>
                        <div class="events-list-content" id="events-list">
                            <div class="loading">
                                <div>⏳ Loading events...</div>
                            </div>
                        </div>
                    </div>

                    <!-- MOI Entries Panel -->
                    <div class="moi-panel">
                        <div id="moi-panel-placeholder" class="empty-state" style="padding: 6rem 2rem;">
                            <svg fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2"></path>
                            </svg>
                            <h3>Select an Event</h3>
                            <p>Choose an event from the list to view and manage MOI entries</p>
                        </div>

                        <div id="moi-panel-content" class="hidden">
                            <div class="moi-panel-header">
                                <div class="moi-panel-title" id="selected-event-title"></div>
                                <div id="selected-event-meta" style="color: #6b7280; font-size: 0.875rem;"></div>
                                <div class="moi-panel-actions">
                                    <button class="btn-primary" onclick="openAddMoiModal()">
                                        Add MOI Entry
                                    </button>
                                    <button class="btn-secondary" onclick="exportEventPDF()">
                                        Export PDF
                                    </button>
                                    <button class="btn-secondary" onclick="editSelectedEvent()">Edit Event</button>
                                    <button class="btn-danger" onclick="deleteSelectedEvent()">Delete Event</button>
                                </div>
                            </div>
                            <div class="moi-panel-content" id="moi-entries-list">
                                <div class="loading">
                                    <div>Loading MOI entries...</div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- Add Event Modal -->
    <div id="event-modal" class="modal">
        <div class="modal-content">
            <div class="modal-header">
                <h3 id="event-modal-title">Create New Event</h3>
            </div>
            <form id="event-form" onsubmit="handleEventSubmit(event)">
                <input type="hidden" id="event-id">
                
                <div class="form-group">
                    <label>Event Title *</label>
                    <input type="text" id="event-title" placeholder="e.g., Wedding - Name & Name" required>
                </div>
                
                <div class="form-group">
                    <label>Event Type *</label>
                    <select id="event-type" required>
                        <option value="">Select Type</option>
                        <option value="Wedding">Wedding</option>
                        <option value="Ceremony">Ceremony</option>
                        <option value="Birthday">Birthday</option>
                        <option value="Housewarming">Housewarming</option>
                        <option value="Anniversary">Anniversary</option>
                        <option value="Celebration">Celebration</option>
                        <option value="Other">Other</option>
                    </select>
                </div>
                
                <div class="form-group">
                    <label>Host Name *</label>
                    <input type="text" id="event-host" placeholder="Enter host name" required>
                </div>
                
                <div class="form-group">
                    <label>Venue *</label>
                    <input type="text" id="event-venue" placeholder="Enter venue name" required>
                </div>
                
                <div class="form-group">
                    <label>Address *</label>
                    <input type="text" id="event-address" placeholder="Enter address" required>
                </div>
                
                <div class="form-group">
                    <label>Assign Staff (Optional)</label>
                    <select id="event-staff" multiple style="height: 100px;">
                    </select>
                </div>
                
                <div class="modal-actions">
                    <button type="button" class="btn-cancel" onclick="closeModal('event-modal')">Cancel</button>
                    <button type="submit" class="btn-primary" id="event-submit-btn">Create Event</button>
                </div>
            </form>
        </div>
    </div>

    <!-- Add MOI Entry Modal -->
    <div id="moi-modal" class="modal">
        <div class="modal-content">
            <div class="modal-header">
                <h3>Add MOI Entry</h3>
            </div>
            <form id="moi-form" onsubmit="handleMoiSubmit(event)">
                <div class="form-group">
                    <label>Name *</label>
                    <input type="text" id="moi-name" placeholder="Enter giver name" required>
                </div>
                
                <div class="form-group">
                    <label>Phone</label>
                    <input type="tel" id="moi-phone" placeholder="9876543210">
                </div>
                
                <div class="form-group">
                    <label>MOI Type *</label>
                    <select id="moi-type" required>
                        <option value="">Select Type</option>
                        <option value="1">Cash</option>
                        <option value="2">Gift</option>
                        <option value="3">Cheque</option>
                        <option value="4">Online Transfer</option>
                    </select>
                </div>
                
                <div class="form-group">
                    <label>Amount (₹) *</label>
                    <input type="number" id="moi-amount" placeholder="5000" required min="0">
                </div>
                
                <div class="form-group">
                    <label>Notes</label>
                    <textarea id="moi-notes" rows="3" placeholder="Any additional notes..."></textarea>
                </div>
                
                <div class="modal-actions">
                    <button type="button" class="btn-cancel" onclick="closeModal('moi-modal')">Cancel</button>
                    <button type="submit" class="btn-primary">Add Entry</button>
                </div>
            </form>
        </div>
    </div>

    <!-- Toast Notification -->
    <div id="toast" class="toast">
        <span id="toast-message"></span>
    </div>

    </div>

    <!-- Add User Modal -->
    <div id="user-modal" class="modal">
    </div>

    <!-- Edit User Modal -->
    <div id="edit-user-modal" class="modal">
    </div>