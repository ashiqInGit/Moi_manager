

function openEventsModule(){
    switchModule(Constants.MODULE.EVENTS);
    loadEvents()
}


// State management
let allEvents = [];
let selectedEventId = null;
let moiEntries = [];

const MOI_TYPE_MAP = {
    1: 'Cash',
    2: 'Gift',
    3: 'Cheque',
    4: 'Online'
};



function loadEvents() {
    $.ajax({
        url: `/api/events`,
        method: 'GET',
        success: function(response) {
            if (response.code === 200 && response.events) {
                allEvents = response.events;
                renderEventsList(response.events);
            }
        },
        error: function(xhr, status, error) {
            console.error('Error loading events:', error);
            showToast('Failed to load events', 'error');
            $('#events-list').html('<div class="empty-state"><p>Failed to load events</p></div>');
        }
    });
}

function renderEventsList(events) {
    const $list = $('#events-list');
    $list.empty();
    
    if (!events || events.length === 0) {
        $list.html('<div class="empty-state"><p>No events yet. Create your first event!</p></div>');
        return;
    }
    
    events.forEach(event => {
        const $item = $(`
            <div class="event-list-item" data-event-id="${event.id}">
                <div class="event-list-item-title">${escapeHtml(event.title)}</div>
                <div class="event-list-item-meta">
                    ${escapeHtml(event.event_type)} • ${escapeHtml(event.host_name)}
                </div>
                <div class="event-list-item-meta" style="margin-top: 0.25rem;">
                    ${escapeHtml(event.venue)}
                </div>
            </div>
        `);
        
        $item.on('click', function() {
            selectEvent(event.id);
        });
        
        $list.append($item);
    });
}

function selectEvent(eventId) {
    selectedEventId = eventId;
    const event = allEvents.find(e => e.id === eventId);
    
    if (!event) return;
    $('.event-list-item').removeClass('selected');
    $(`.event-list-item[data-event-id="${eventId}"]`).addClass('selected');
    $('#moi-panel-placeholder').addClass('hidden');
    $('#moi-panel-content').removeClass('hidden');
    $('#selected-event-title').text(event.title);
    $('#selected-event-meta').text(`${event.event_type} • Host: ${event.host_name} • ${event.venue}, ${event.address}`);
    loadMoiEntries(eventId);
}

function openAddEventModal() {
    $('#event-modal-title').text('Create New Event');
    $('#event-submit-btn').text('Create Event');
    $('#event-form')[0].reset();
    $('#event-id').val('');
    $('#event-modal').addClass('show');
}

function handleEventSubmit(e) {
    e.preventDefault();
    
    const eventId = $('#event-id').val();
    const selectedStaff = $('#event-staff').val() || [];
    const assignedUsers = selectedStaff.map(id => parseInt(id));
    
    const eventData = {
        title: $('#event-title').val(),
        event_type: $('#event-type').val(),
        host_name: $('#event-host').val(),
        venue: $('#event-venue').val(),
        address: $('#event-address').val(),
        created_by: 3, //dummy code
        assigned_users: assignedUsers
    };
    
    if (eventId) {
        updateEvent(eventId, eventData);
    } else {
        createEvent(eventData);
    }
}

function createEvent(eventData) {
    $.ajax({
        url: `/api/events`,
        method: 'POST',
        contentType: 'application/json',
        data: JSON.stringify(eventData),
        success: function(response) {
            if (response.code === 201) {
                showToast('Event created successfully!', 'success');
                closeModal('event-modal');
                loadEvents();
            }
        },
        error: function(xhr) {
            showToast('Failed to create event', 'error');
        }
    });
}

function updateEvent(eventId, eventData) {
    $.ajax({
        url: `/api/events/${eventId}`,
        method: 'PUT',
        contentType: 'application/json',
        data: JSON.stringify(eventData),
        success: function(response) {
            if (response.code === 200) {
                showToast('Event updated successfully!', 'success');
                closeModal('event-modal');
                loadEvents();
                if (selectedEventId === parseInt(eventId)) {
                    selectEvent(eventId);
                }
            }
        },
        error: function(xhr) {
            showToast('Failed to update event', 'error');
        }
    });
}

function editSelectedEvent() {
    if (!selectedEventId) return;
    
    const event = allEvents.find(e => e.id === selectedEventId);
    if (!event) return;
    
    $('#event-modal-title').text('Edit Event');
    $('#event-submit-btn').text('Update Event');
    $('#event-id').val(event.id);
    $('#event-title').val(event.title);
    $('#event-type').val(event.event_type);
    $('#event-host').val(event.host_name);
    $('#event-venue').val(event.venue);
    $('#event-address').val(event.address);
    $('#event-staff').val(event.assigned_users || []);
    
    $('#event-modal').addClass('show');
}

function deleteSelectedEvent() {
    if (!selectedEventId) return;
    
    if (!confirm('Are you sure you want to delete this event? This will also delete all MOI entries associated with it.')) {
        return;
    }
    
    $.ajax({
        url: `/api/events/${selectedEventId}`,
        method: 'DELETE',
        success: function(response) {
            if (response.code === 200) {
                showToast('Event deleted successfully!', 'success');
                selectedEventId = null;
                $('#moi-panel-content').addClass('hidden');
                $('#moi-panel-placeholder').removeClass('hidden');
                loadEvents();
            }
        },
        error: function(xhr) {
            showToast('Failed to delete event', 'error');
        }
    });
}

// ==================== MOI ENTRY MANAGEMENT ====================

function loadMoiEntries(eventId) {
    $('#moi-entries-list').html('<div class="loading"><div>⏳ Loading MOI entries...</div></div>');
    
    $.ajax({
        url: `/api/moi-entries/event/${eventId}`,
        method: 'GET',
        success: function(response) {
            if (response.code === 200) {
                moiEntries = response.moi_entries || [];
                renderMoiEntries(moiEntries);
            }
        },
        error: function(xhr) {
            console.error('Error loading MOI entries:', xhr);
            $('#moi-entries-list').html('<div class="empty-state"><p>Failed to load MOI entries</p></div>');
        }
    });
}

function renderMoiEntries(entries) {
    const $list = $('#moi-entries-list');
    $list.empty();
    
    if (!entries || entries.length === 0) {
        $list.html(`
            <div class="empty-state">
                <svg fill="none" stroke="currentColor" viewBox="0 0 24 24" style="width: 60px; height: 60px; margin: 0 auto 1rem;">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"></path>
                </svg>
                <p>No MOI entries yet</p>
                <p style="font-size: 0.875rem; margin-top: 0.5rem;">Click "Add MOI Entry" to get started</p>
            </div>
        `);
        return;
    }
    
    // Calculate totals
    const totalAmount = entries.reduce((sum, entry) => sum + entry.amount, 0);
    const avgAmount = Math.round(totalAmount / entries.length);
    
    // Add summary card
    $list.append(`
        <div style="background: linear-gradient(135deg, #7c3aed, #a855f7); padding: 1.5rem; border-radius: 12px; color: white; margin-bottom: 1.5rem;">
            <div style="display: grid; grid-template-columns: repeat(3, 1fr); gap: 1rem; text-align: center;">
                <div>
                    <div style="font-size: 0.875rem; opacity: 0.9;">Total MOI</div>
                    <div style="font-size: 1.75rem; font-weight: bold; margin-top: 0.25rem;">₹${totalAmount.toLocaleString()}</div>
                </div>
                <div>
                    <div style="font-size: 0.875rem; opacity: 0.9;">Total Entries</div>
                    <div style="font-size: 1.75rem; font-weight: bold; margin-top: 0.25rem;">${entries.length}</div>
                </div>
                <div>
                    <div style="font-size: 0.875rem; opacity: 0.9;">Average</div>
                    <div style="font-size: 1.75rem; font-weight: bold; margin-top: 0.25rem;">₹${avgAmount.toLocaleString()}</div>
                </div>
            </div>
        </div>
    `);
    
    // Add entries
    entries.forEach(entry => {
        const moiTypeText = MOI_TYPE_MAP[entry.moi_type] || 'Unknown';
        const moiTypeBadge = moiTypeText.toLowerCase();
        const createdDate = formatDate(entry.created_at);
        
        const $card = $(`
            <div class="moi-entry-card">
                <div class="moi-entry-header">
                    <div>
                        <div class="moi-entry-name">${escapeHtml(entry.name)}</div>
                        <span class="badge ${moiTypeBadge}">${moiTypeText}</span>
                    </div>
                    <div class="moi-entry-amount">₹${entry.amount.toLocaleString()}</div>
                </div>
                <div class="moi-entry-details">
                    ${entry.phone ? `<div>📞 ${escapeHtml(entry.phone)}</div>` : '<div>📞 No phone</div>'}
                    <div>📅 ${createdDate}</div>
                </div>
                ${entry.notes ? `<div style="margin-top: 0.75rem; padding-top: 0.75rem; border-top: 1px solid #e5e7eb; font-size: 0.875rem; color: #6b7280;">
                    <strong>Notes:</strong> ${escapeHtml(entry.notes)}
                </div>` : ''}
                <div class="moi-entry-actions">
                    <button class="btn-danger" onclick="deleteMoiEntry(${entry.id})" style="font-size: 0.875rem; padding: 0.5rem 1rem;">
                        🗑️ Delete
                    </button>
                </div>
            </div>
        `);
        
        $list.append($card);
    });
}

function openAddMoiModal() {
    if (!selectedEventId) {
        showToast('Please select an event first', 'error');
        return;
    }
    
    $('#moi-form')[0].reset();
    $('#moi-modal').addClass('show');
}

function handleMoiSubmit(e) {
    e.preventDefault();
    
    if (!selectedEventId) {
        showToast('No event selected', 'error');
        return;
    }
    
    const moiData = {
        event_id: selectedEventId,
        name: $('#moi-name').val(),
        phone: $('#moi-phone').val() || null,
        moi_type: parseInt($('#moi-type').val()),
        amount: parseFloat($('#moi-amount').val()),
        notes: $('#moi-notes').val() || null,
        created_at: new Date().toISOString().replace('T', ' ').substring(0, 19)
    };
    
    $.ajax({
        url: `/api/moi-entries`,
        method: 'POST',
        contentType: 'application/json',
        data: JSON.stringify(moiData),
        success: function(response) {
            if (response.code === 201) {
                showToast('MOI entry added successfully!', 'success');
                closeModal('moi-modal');
                loadMoiEntries(selectedEventId);
            }
        },
        error: function(xhr) {
            showToast('Failed to add MOI entry', 'error');
        }
    });
}

function deleteMoiEntry(moiId) {
    if (!confirm('Are you sure you want to delete this MOI entry?')) {
        return;
    }
    
    $.ajax({
        url: `/api/moi-entries/${moiId}`,
        method: 'DELETE',
        success: function(response) {
            if (response.code === 200) {
                showToast('MOI entry deleted successfully!', 'success');
                loadMoiEntries(selectedEventId);
            }
        },
        error: function(xhr) {
            showToast('Failed to delete MOI entry', 'error');
        }
    });
}

function exportEventPDF() {
    if (!selectedEventId) {
        showToast('No event selected', 'error');
        return;
    }
    
    // Open PDF in new window/tab
    const pdfUrl = `api/events/export/event/${selectedEventId}`;
    window.open(pdfUrl, '_blank');
    showToast('Exporting PDF...', 'success');
}

// ==================== UTILITY FUNCTIONS ====================

function escapeHtml(text) {
    if (!text) return '';
    const map = {
        '&': '&amp;',
        '<': '&lt;',
        '>': '&gt;',
        '"': '&quot;',
        "'": '&#039;'
    };
    return text.toString().replace(/[&<>"']/g, m => map[m]);
}

function formatDate(dateString) {
    if (!dateString) return '';
    const date = new Date(dateString);
    return date.toLocaleDateString('en-IN', { 
        year: 'numeric', 
        month: 'short', 
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
    });
}

function showToast(message, type = 'success') {
    const $toast = $('#toast');
    $('#toast-message').text(message);
    $toast.removeClass('success error').addClass(type).addClass('show');
    
    setTimeout(() => {
        $toast.removeClass('show');
    }, 3000);
}

function closeModal(modalId) {
    $(`#${modalId}`).removeClass('show');
}

function closeAllModals() {
    $('.modal').removeClass('show');
}