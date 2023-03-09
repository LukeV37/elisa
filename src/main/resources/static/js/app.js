var stompClient = null;

function setConnected(connected) {
    //$("#connect").prop("disabled", connected);
    //$("#disconnect").prop("disabled", !connected);
    if (connected) {
        $("#conversation").show();
    }
    else {
        $("#conversation").hide();
    }
    $("#notifs").html("");
}

function wsconnect(pathWS) {
    var socket = new SockJS(pathWS);
    stompClient = Stomp.over(socket);
    stompClient.connect({}, function (frame) {
        setConnected(true);
        if(pathWS==='/elisa/display') {
            stompClient.subscribe('/topic/notifications', function (greeting) {
                showNotification(JSON.parse(greeting.body).content);
            });
            stompClient.subscribe('/topic/counter', function (greeting) {
                showBadge(JSON.parse(greeting.body).content);
            });
        }
        else if(pathWS==='/elisa/replyTo') {
            stompClient.subscribe('/topic/notifications', function (greeting) {
                showNotificationReply(JSON.parse(greeting.body).content);
            });
        }
        else if(pathWS==='/elisa/edit') {
            stompClient.subscribe('/topic/notifications', function (greeting) {
                showNotificationEdit(JSON.parse(greeting.body).content);
            });
        }
    });
}
function wsdisconnect() {
    if (stompClient !== null) {
        stompClient.disconnect();
    }
    setConnected(false);
}

/*function sendName() {
    stompClient.send("/app/hello", {}, JSON.stringify({'name': $("#name").val()}));
}*/

function showNotification(message) {
    $("#notifs").html(""); $("#notifs").append("<span class=\"notificationspan\" title=\"Reload your browser page. Ongoing changes in the new entry and reply panels will be lost. You can restore the message text using editor <b>Restore last draft<b>\" >" + message + "</span>");
    $('#insertbutton').button("option", "disabled", true);
}
function showBadge(counter) {
    var val = parseInt($('#newentryCounter').find('.badge').text()) || 0;
    var cnt=val+1;
    $("#newentryCounter").html("");
    $("#newentryCounter").append("<span class=\"badge badge-danger\" title=\"New entry is available. Reload your datatable using Reload button below\">" + cnt + "</span>");
}
function showNotificationReply(message) {
    $("#notifs_reply").html(""); $("#notifs_reply").append("<span class=\"notificationspan\" title=\"Reload your browser page. Ongoing changes in the new entry and reply panels will be lost. You can restore the message text using editor <b>Restore last draft<b>\">" + message + "</span>");
    $('#replybutton').button("option", "disabled", true);
}
function showNotificationEdit(message) {
    $("#notifs_edit").html(""); $("#notifs_edit").append("<span class=\"notificationspan\" title=\"Reload your browser page. Ongoing changes in the new entry and reply panels will be lost. You can restore the message text using editor <b>Restore last draft<b>\">" + message + "</span>");
    $('#updatebutton').button("option", "disabled", true);
}