var stompClient = null;

function setConnected(connected) {
    //$("#connect").prop("disabled", connected);
    //$("#disconnect").prop("disabled", !connected);
    if (connected) {
        $("#conversation").show();
        //$("#newentryCounter").show();
    }
    else {
        $("#conversation").hide();
        //$("#newentryCounter").hide();
    }
    $("#notifs").html("");
}

function wsconnect() {
    var socket = new SockJS('/elisa/display');
   stompClient = Stomp.over(socket);
    stompClient.connect({}, function (frame) {
        setConnected(true);
        //console.log('Connected: ' + frame);
        stompClient.subscribe('/topic/notifications', function (greeting) {
            showNotification(JSON.parse(greeting.body).content);
        });
        stompClient.subscribe('/topic/counter', function (greeting) {
            showBadge(JSON.parse(greeting.body).content);
        });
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
    $("#notifs").html(""); $("#notifs").append("<span class=\"notificationspan\">" + message + "</span>");
}
function showBadge(counter) {
    var val = parseInt($('#newentryCounter').find('.badge').text()) || 0;
    var cnt=val+1;
    $("#newentryCounter").html("");
    $("#newentryCounter").append("<span class=\"badge badge-danger\" title=\"New entry is available. Reload your datatable using Reload button below\">" + cnt + "</span>");
}