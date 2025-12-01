

    // Close Modal
    function closeModal(modalId) {
        $(`#${modalId}`).removeClass('show');
        $('body').css('overflow', '');
    }

    // Handle Add User
    function handleAddUser(event) {
        event.preventDefault();
        
        const name = $('#user-name').val();
        const role = $('#user-role').val();
        const email = $('#user-email').val();
        const phone = $('#user-phone').val();

        // Add to table
        const badge = role === 'admin' ? 'admin' : 'staff';
        const roleText = role.charAt(0).toUpperCase() + role.slice(1);
        
        const newRow = `
            <tr>
                <td style="font-weight: 600;">${name}</td>
                <td><span class="badge ${badge}">${roleText}</span></td>
                <td>${email}</td>
                <td>${phone}</td>
                <td>
                    <div class="action-buttons">
                        <button class="btn-icon edit">✏️</button>
                        <button class="btn-icon delete" onclick="deleteRow(this)">🗑️</button>
                    </div>
                </td>
            </tr>
        `;
        
        $('#users-table').append(newRow);
        
        // Clear form and close modal
        $('#user-name, #user-email, #user-phone').val('');
        $('#user-role').val('');
        closeModal('user-modal');
        
        alert('User added successfully!');
    }

    // Handle Add Event
    function handleAddEvent(event) {
        event.preventDefault();
        
        const name = $('#event-name').val();
        const date = $('#event-date').val();
        const staff = $('#event-staff option:selected').text();
        const description = $('#event-description').val();

        const newEventCard = `
            <div class="event-card">
                <div class="event-header">
                    <div>
                        <div class="event-title">${name}</div>
                        <div class="event-date">Date: ${date}</div>
                    </div>
                    <span class="badge active">Active</span>
                </div>
                <div class="event-stats">
                    <div class="event-stat purple">
                        <div class="event-stat-label">Total Moi</div>
                        <div class="event-stat-value">₹0</div>
                    </div>
                    <div class="event-stat blue">
                        <div class="event-stat-label">Total Entries</div>
                        <div class="event-stat-value">0</div>
                    </div>
                    <div class="event-stat green">
                        <div class="event-stat-label">Avg. Amount</div>
                        <div class="event-stat-value">₹0</div>
                    </div>
                </div>
                <div class="event-actions">
                    <button class="btn-primary" style="flex: 2;" onclick="openAddMoiModal('${name}')">
                        <svg width="16" height="16" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4"></path>
                        </svg>
                        Add Moi Entry
                    </button>
                    <button class="btn-secondary">View Details</button>
                    <button class="btn-secondary">✏️</button>
                </div>
            </div>
        `;
        
        $('#events-grid').prepend(newEventCard);
        
        // Clear form and close modal
        $('#event-name, #event-date, #event-description').val('');
        $('#event-staff').val('');
        closeModal('event-modal');
        
        alert('Event created successfully!');
    }

    // Handle Add Moi Entry
    function handleAddMoi(event) {
        event.preventDefault();
        
        const giver = $('#moi-giver').val();
        const amount = $('#moi-amount').val();
        const type = $('#moi-type option:selected').text();
        const contact = $('#moi-contact').val();
        const notes = $('#moi-notes').val();
        const eventName = $('#moi-event-name').text();
        const today = new Date().toISOString().split('T')[0];

        // Add to recent entries table
        const newEntry = `
            <tr>
                <td>${giver}</td>
                <td style="font-weight: 600; color: #7c3aed;">₹${parseInt(amount).toLocaleString()}</td>
                <td>${type}</td>
                <td>${today}</td>
                <td>${eventName}</td>
            </tr>
        `;
        
        $('#recent-entries').prepend(newEntry);
        
        // Clear form and close modal
        $('#moi-giver, #moi-amount, #moi-contact, #moi-notes').val('');
        $('#moi-type').val('');
        closeModal('moi-modal');
        
        alert('Moi entry added successfully!');
    }

    // Delete Row
    function deleteRow(button) {
        if (confirm('Are you sure you want to delete this entry?')) {
            $(button).closest('tr').fadeOut(300, function() {
                $(this).remove();
            });
        }
    }