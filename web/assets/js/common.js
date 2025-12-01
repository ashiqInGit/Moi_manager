
function makeApiCall(url, method, data, callBackMethod) {
    $.ajax({
        url: url,
        method: method,
        data: data,
        contentType: "application/json",
        success: function(response) {
            if (callBackMethod && typeof callBackMethod === 'function') {
                callBackMethod(response);
            }
        },
        error: function(error) {
            console.error('API call failed:', error);
        }
    });
}


function switchModule(module){
    let currentModule = Constants.MODULE[$(".nav-item.active").data("module").toUpperCase()];
    if(module == currentModule){
        return;
    }
    $("#" + module.module_id).removeClass("hidden")
    $("#" + module.sidebar_button_id).addClass("active");

    $("#" + currentModule.module_id).addClass("hidden")
    $("#" + currentModule.sidebar_button_id).removeClass("active");
}


function show(id) {
    $('#' + id).addClass('show');
    $('body').css('overflow', 'hidden');
}