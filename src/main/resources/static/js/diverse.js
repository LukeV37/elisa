//calculate the tinymce text size
function getTextBodySize(id) {
    var body = tinymce.get(id).getBody(), text = tinymce.trim(body.innerText || body.textContent);

    return {
        chars: text.length
    };
}
//load a template file into the tinymce editor
function loadTemplate(option_name) {
    $.ajaxSetup({async: false});
    $.get(contextPath+"/retrievePresetText", { option_name: option_name}, function(data) {
        txt=data;
    }, 'text');
    $.ajaxSetup({async: true});
    //console.log("template text "+txt);
    if(txt!='') {
        tinyMCE.activeEditor.setContent("");
        tinyMCE.activeEditor.setContent(txt);
    }
}


function TrimString(sInString) {
    if ( sInString ) {
        sInString = sInString.replace( /^\s+/g, "" );// strip leading
        return sInString.replace( /\s+$/g, "" );// strip trailing
    }
}

function getTime() {
    var d = new Date();
    d.setDate(new Date().getDate());
    var time1 = d.toTimeString().substr(0, d.toTimeString().lastIndexOf(" "));
    var time_short = time1.toString().substr(0, time1.toString().lastIndexOf(" "));
    time_short="[".concat(time_short).concat("]");
    return time_short;
}

var rowCount = 0;
function addFile(table) {
    rowCount++;
    var i=rowCount;
    var tbody = table.getElementsByTagName("tbody")[0];

    var row = document.createElement("TR");
    var cell2= document.createElement("TD");var cell1 = document.createElement("TD");
    var input = document.createElement("INPUT");
    input.type="file";
    input.name="file["+rowCount+"]";input.id="file["+rowCount+"]";var inputid="file["+rowCount+"]";
    cell1.appendChild(input);

    var removeSpan = document.createElement("INPUT");
    removeSpan.type="button";
    removeSpan.value = "Remove";
    removeSpan.onclick=function() {removeFile(i,table); return false;};
    cell1.appendChild(removeSpan);
    cell1.setAttribute("colspan","6");

    row.id="file-"+rowCount;
    row.appendChild(cell2);row.appendChild(cell1);
    if(table.id=="edittable"){
        $("#edittable tr:last").prev().before(row);
    }
    else {
        tbody.appendChild(row);
    }
    document.getElementById(inputid).scrollIntoView();
    return false;
}

function removeFile(i,table) {
    var tbody = table.getElementsByTagName("tbody")[0];
    var rowid="file-"+i;
    var theRow=document.getElementById(rowid);
    theRow.parentNode.removeChild(theRow);
}

function RefreshDelay(func,interval) {
    setTimeout(func, interval);
}

function resetFilters() {
    var selObj = document.getElementById('from');
    selObj.value="";
    selObj = document.getElementById('to');
    selObj.value="";
    document.search.author.value="";
    document.search.subject.value="";
    document.search.filterbody.value="";
    document.getElementById("entryID").value="";
    document.getElementById("user").value="";
    var $radioss = $('input:radio[name="status"]');
    if($radioss.is(':checked') === true) {
        $radioss.prop('checked', false);
    }
    $("#selectboxMT").multiselect("uncheckAll");
    $("#selectboxSA").multiselect("uncheckAll");
    var $radios = $('input:radio[name="lastXmonths"]');
    if($radios.is(':checked') === true) {
        $radios.prop('checked', false);
    }
    $('#filtertable tr[name=level1mt-row]').remove();
    $('#filtertable tr[name=level2mt-row]').remove();
    var $checkboxs = $('input:checkbox[name$="MC"]');
    if($checkboxs.is(':checked') === true) {
        $checkboxs.prop('checked', false);
    }
}

//level is not used as the fucntion is used always to get the L1 options.
//new config: these L1 options per MT are in MT2OPTIONS table
function getL1AttrByMT(mt) {
    var arrayattrib_name = [];
    $.ajaxSetup({async: false});
    $.get(contextPath + "/retrieveL1AttributesByMT", {mt_type: mt}, function (data) {
        arrayattrib_name = data;
    }, 'json');
    $.ajaxSetup({async: true});
    //console.log(arrayattrib_name);
    return arrayattrib_name;
}
function getL1ValuesByMT(attrib_name,mt) {
    var arrayoptVal = [];
    $.ajaxSetup({async: false});
    $.get(contextPath+"/retrieveAdditionalAttributesValuesByAttrib", { attrib_name:attrib_name ,mt_name:mt}, function(data) {
        arrayoptVal=data;
    }, 'json');
    $.ajaxSetup({async: true});
    return arrayoptVal;
}
function fillL1Option(mt, table,elemSA) {
    var hide_empty_list=true;
    var attrib_name="";
    var arrayattrib_name, arrayoptVal;
    var optVal="";var elemType="";
    var idx = $('table[id='+table+'] tr[name=insert_after]').index();
    $.ajaxSetup({async: false});
    $.get(contextPath+"/retrieveL1AttributesByMT", { mt_type: mt }, function(data) {
        arrayattrib_name=data;
    }, 'json');
    $.ajaxSetup({async: true});

    // ["ShiftSummary_Desk"]
    // from json attrib_name Onl_RunNumber,Onl_RunType,Onl_NumEvents,Onl_Recording,Onl_Partition,Onl_Database,Onl_TriggerKeys,Onl_RunOK attrib_name.length is 8
    // ["Onl_RunNumber","Onl_RunType","Onl_NumEvents","Onl_Recording","Onl_Partition","Onl_Database","Onl_TriggerKeys","Onl_RunOK"]
    //console.log("from json arrayattrib_name "+arrayattrib_name+" arrayattrib_name.length is "+arrayattrib_name.length);

    for ( var i = 0; i < arrayattrib_name.length; i++) {
        var attrib_name = arrayattrib_name[i];
        //console.log(attrib_name);

        //get the element type; return text
        $.ajaxSetup({async: false});
        $.get(contextPath+"/retrieveElementType", { attrib_name:attrib_name, opt_name:mt  }, function(data) {
            elemType=data;
        }, 'text');
        $.ajaxSetup({async: true});
        //console.log("elem type "+elemType);

        $.ajaxSetup({async: false});
        $.get(contextPath+"/retrieveAdditionalAttributesValuesByAttrib", { attrib_name:attrib_name ,mt_name:mt}, function(data) {
            arrayoptVal=data;
        }, 'json');
        $.ajaxSetup({async: true});

        insertRowAttrib_name_values(mt, attrib_name, arrayoptVal, elemType, table, idx, elemSA, "level1mt",mt);
        idx++;
    }
        var elems = $('.hasDefaultValue');
        //console.log("elems" + elems.length);
        for (i = 0; i < elems.length; i++) {
            var type = elems[i].getAttribute("type");
            //console.log(type);
            if (type == "radio" || type == "checkbox") {
                elems[i].onclick();
            }
        }
}
//level is always L2
function fillAdditionalL2(mt, opt_name, table,parent_attrib) {
    //console.log("fillAdditionalL2 " + opt_name+" "+parent_attrib+ " "+table);
    var hide_empty_list=true;
    var optVal="";var elemType="";
    var arrayattrib_name, arrayoptVal;
    var idx = $('table[id='+table+'] tr[name=level1mt-row]').index();
    //console.log("idx"+idx);
    //tell the post to be syncronous with the rest
    $.ajaxSetup({async: false});
    $.get(contextPath+"/getAdditionalOptions", { opt_parent:opt_name, mt:mt }, function(data) {
        arrayattrib_name=data;
    }, 'json');
    $.ajaxSetup({async: true});
    parent_attrib=parent_attrib.split(' ').join('_');
    if ($('table[id='+table+'] tr[name=level2mt-row] td[name=last-td1]').length ) { $('table[id='+table+'] tr.'+parent_attrib+'[name="level2mt-row"]').remove(); }
    for ( var i = 0; i < arrayattrib_name.length; i++) {
        var attrib_name = arrayattrib_name[i];

        $.ajaxSetup({async: false});
        $.get(contextPath+"/retrieveAdditionalAttributesValuesByAttrib", { attrib_name:attrib_name,mt_name:mt,opt_parent:opt_name}, function(data) {
            arrayoptVal=data;
        }, 'json');
        $.ajaxSetup({async: true});

        //get the element type
        $.ajaxSetup({async: false});
        $.get(contextPath+"/retrieveElementType", { attrib_name:attrib_name, opt_name:opt_name  }, function(data) {
            elemType=data;
        }, 'text');
        $.ajaxSetup({async: true});
        //console.log("L2 elem type "+elemType);
        insertRowAttrib_name_values(mt,attrib_name,arrayoptVal ,elemType, table,idx, null,"level2mt",parent_attrib);
        idx++;
    }
}

function insertRowAttrib_name_values(mt, attrib_name, arrayoptVal,elemType, table, idx, elemSA,levelmt,parent) {
    parent=parent.split(' ').join('_');
    var optDefaultValue=geOptionDefaultValue(attrib_name);
    //console.log("attrib_name:"+attrib_name+" parent:"+parent);
    var tr=document.createElement("TR");tr.setAttribute("name",levelmt+"-row"); tr.setAttribute("class",parent); //set class name for removing purposes; first remove spaces else is not removed
    var td1=document.createElement("TD");td1.setAttribute("name","last-td1");td1.innerHTML=attrib_name+":";if(table=="replytable"){td1.className="replytable-th-row";}
    var errlabel=document.createElement("label"); errlabel.className="NE-error";
    td1.appendChild(errlabel);
    var td2=document.createElement("TD");td2.setAttribute("name","last-td2");td2.setAttribute("colspan","6");
    if(elemType=="drop-down"){
        var s=document.createElement("SELECT");s.setAttribute("name",levelmt);

        //no need to fill SA and subject with the preset values for the search tab
        if(table=="filtertable") {
            if(levelmt=="level1mt") s.setAttribute("onchange", "fillAdditionalL2(\""+mt+"\",this.value,\""+table+"\",\""+attrib_name+"\");fillPresetSubOption(this.value);");
         }
        //no need to fill subject with the preset values for the notification tab
        else if(table=="notificationconfig") {
            if(levelmt=="level1mt") s.setAttribute("onchange","fillAdditionalL2(\""+mt+"\",this.value,\""+table+"\",\""+attrib_name+"\");refreshSA4Option(this.value,\""+mt+"\",\""+elemSA+"\");fillPresetSubOption(this.value);");
         }
        //insert and reply
        else {
            if(levelmt=="level1mt") s.setAttribute("onchange","loadTemplate(this.value);fillPresetSubject(this.value,\""+mt+"\");fillAdditionalL2(\""+mt+"\",this.value,\""+table+"\",\""+attrib_name+"\");refreshSA4Option(this.value,\""+mt+"\",\""+elemSA+"\");fillPresetSubOption(this.value);");
            else if(levelmt=="level2mt") s.setAttribute("onchange","loadTemplate(this.value);fillPresetSubject(this.value,\""+mt+"\");");
       }
        var x=document.createElement('option');
        //if the table is for the search, add option "*" instead of "Choose one"
        if(table=="filtertable")    var y=document.createTextNode('*');
        else                        var y=document.createTextNode('Choose one');
        x.appendChild(y);
        s.appendChild(x);

        for(var i = 0; i <arrayoptVal.length; i++){
            var ab  = TrimString(arrayoptVal[i]); //remove spaces
            //console.log(ab);
            var o=document.createElement('option');
            var m=document.createTextNode(ab);
            o.appendChild(m);
            s.appendChild(o);
            if(optDefaultValue==ab){
                s.value=ab; s.setAttribute("class","hasDefaultValue");
            }
        }
    }
    //if you want to use templates, the buttons need to be radio
    else if(elemType=="radio"){
        var s=document.createElement("div");s.setAttribute("name",levelmt);s.id="div"+levelmt;
        for(var i = 0; i <arrayoptVal.length; i++){
            var ab  = TrimString(arrayoptVal[i]); //remove spaces
            var o=document.createElement('INPUT'); o.id=levelmt+"_"+ab; o.name=levelmt+"_radio_"+attrib_name; o.type = "radio"; o.value=ab;o.setAttribute("style","margin-left: 10px;display:inline-block;");
            //if the button has a default value, get it from the db configuration
            //console.log("attrib_name "+attrib_name+" ab "+ab);
            if(optDefaultValue==ab){
                o.setAttribute("checked",true); o.setAttribute("class","hasDefaultValue");
            }

            if(table=="filtertable") {
                if(levelmt=="level1mt") o.setAttribute("onclick","fillAdditionalL2(\""+mt+"\",this.value,\""+table+"\",\""+attrib_name+"\");fillPresetSubOption(this.value);");
            }
            //no need to fill subject with the preset values for the notification tab
            else if(table=="notificationconfig") {
                if(levelmt=="level1mt") o.setAttribute("onclick","fillAdditionalL2(\""+mt+"\",this.value,\""+table+"\",\""+attrib_name+"\");refreshSA4Option(this.value,\""+mt+"\",\"insertSA\");fillPresetSubOption(this.value)");
            }
            //insert
            else if (table=="netable"){
                if(levelmt=="level1mt") o.setAttribute("onclick","loadTemplate(this.value);fillPresetSubject(this.value,\""+mt+"\");fillAdditionalL2(\""+mt+"\",this.value,\""+table+"\",\""+attrib_name+"\");refreshSA4Option(this.value,\""+mt+"\",\"insertSA\");fillPresetSubOption(this.value)");
                else if(levelmt=="level2mt") o.setAttribute("onclick","loadTemplate(this.value);fillPresetSubject(this.value,\""+mt+"\");refreshSA4Option(this.value,\""+mt+"\",\"insertSA\");fillPresetSubOption(this.value)");
            }
            //reply do not loadTemplate
            else {
                if(levelmt=="level1mt") o.setAttribute("onclick","fillPresetSubject(this.value,\""+mt+"\");fillAdditionalL2(\""+mt+"\",this.value,\""+table+"\",\""+attrib_name+"\");refreshSA4Option(this.value,\""+mt+"\",\"insertSA\");fillPresetSubOption(this.value)");
                else if(levelmt=="level2mt") o.setAttribute("onclick","fillPresetSubject(this.value,\""+mt+"\")");
            }
            var label = document.createElement('label');
            label.appendChild(o);
            label.appendChild(document.createTextNode(ab));label.setAttribute("style","display:inline-block;");
            s.appendChild(label);
        }
    }
    else if(elemType=="multiple" ){
        var s=document.createElement("div");s.setAttribute("name",levelmt);s.id="div"+levelmt;
        if(arrayoptVal.length>1) {
            var toggleAll = document.createElement('INPUT');toggleAll.id = "toggleAll";toggleAll.name="toggleAll";toggleAll.type = "checkbox";
            var label=document.createElement('label');
            label.appendChild(toggleAll);label.appendChild(document.createTextNode("Toggle all"));label.setAttribute("style","display:inline-block;font-style:italic;");
            s.append(label);
        }
        for(var i = 0; i <arrayoptVal.length; i++){
            var ab  = TrimString(arrayoptVal[i]); //remove spaces
            var x=document.createElement('INPUT');x.name=levelmt;x.type="checkbox";x.value=ab;
            x.setAttribute("style","margin-left: 10px;display:inline-block;");

            //if the button has a default value, get it from the db configuration
            //console.log("attrib_name "+attrib_name+" ab "+ab);
            if(optDefaultValue==ab){
                x.setAttribute("checked",true); x.setAttribute("class","hasDefaultValue");
            }

            if(table=="filtertable") {
                if(levelmt=="level1mt") x.setAttribute("onclick","fillAdditionalL2(\""+mt+"\",this.value,\""+table+"\",\""+attrib_name+"\");fillPresetSubOption(this.value);");
            }
            //no need to fill subject with the preset values for the notification tab
            else if(table=="notificationconfig") {
                if(levelmt=="level1mt") x.setAttribute("onclick","fillAdditionalL2(\""+mt+"\",this.value,\""+table+"\",\""+attrib_name+"\");refreshSA4Option(this.value,\""+mt+"\",\""+elemSA+"\");fillPresetSubOption(this.value);");
            }
            //insert and reply
            else {
                if(levelmt=="level1mt") x.setAttribute("onclick","loadTemplate(this.value);fillPresetSubject(this.value,\""+mt+"\");fillAdditionalL2(\""+mt+"\",this.value,\""+table+"\",\""+attrib_name+"\");refreshSA4Option(this.value,\""+mt+"\",\""+elemSA+"\");fillPresetSubOption(this.value);");
                else if(levelmt=="level2mt") x.setAttribute("onclick","loadTemplate(this.value);fillPresetSubject(this.value,\""+mt+"\");");
            }
            var label = document.createElement('label');
            label.appendChild(x);
            label.appendChild(document.createTextNode(ab));label.setAttribute("style","display:inline-block;");
            s.appendChild(label);
        }
    }
    //create an hidden input element to hold attribute name (to be retrieved in Controller)
    //then assign this name to the associated user input text
    else if(elemType=="textbox" ){
        var s=document.createElement("div");s.setAttribute("name",levelmt+"_textbox");s.id="div"+levelmt+"_textbox";
        var att=document.createElement('INPUT');att.name=levelmt+"_attr";att.value=attrib_name;att.type="text";att.setAttribute("style","display:none;");s.appendChild(att);
        if(table=="filtertable"){
            var x=document.createElement("INPUT");x.name=attrib_name;x.type="text";x.setAttribute("value","*");
        }
        else {
            var x=document.createElement("INPUT");x.name=attrib_name;x.type="text";
            if(optDefaultValue!=null) {
                x.value = optDefaultValue;
                x.setAttribute("class", "hasDefaultValue");
            }
        }
        s.appendChild(x);
    }
    else if(elemType=="datetime"){
        var s=document.createElement("div");s.setAttribute("name",levelmt+"_textbox");s.id="div"+levelmt+"_textbox";
        var att=document.createElement('INPUT');att.name=levelmt+"_attr";att.value=attrib_name;att.type="text";att.setAttribute("style","display:none;");s.appendChild(att);
        if(table=="filtertable"){
            var x=document.createElement("INPUT"); x.name=attrib_name; x.type="datetime-local";
            x.setAttribute("value","*");
        }
        else {
            var x=document.createElement("INPUT"); x.name=attrib_name; x.type="datetime-local";
            if(optDefaultValue!=null) {
                x.setAttribute("value", optDefaultValue);
                x.setAttribute("class", "hasDefaultValue");
            }
        }
        s.appendChild(x);
    }
    else if(elemType=="date"){
        var s=document.createElement("div");s.setAttribute("name",levelmt+"_textbox");s.id="div"+levelmt+"_textbox";
        var att=document.createElement('INPUT');att.name=levelmt+"_attr";att.value=attrib_name;att.type="text";att.setAttribute("style","display:none;");s.appendChild(att);
        if(table=="filtertable"){
            var x=document.createElement("INPUT"); x.name=attrib_name; x.type="date";
            x.setAttribute("value","*");
        }
        else {
            var x=document.createElement("INPUT"); x.name=attrib_name; x.type="date";
            if(optDefaultValue!=null) {
                x.setAttribute("value", optDefaultValue);
                x.setAttribute("class", "hasDefaultValue");
            }
        }
        s.appendChild(x);
    }
    td2.appendChild(s);
    tr.appendChild(td1);tr.appendChild(td2);
    $($('table[id='+table+'] tr')[idx]).after(tr);
}


function refreshSA4Option (option_name, option_parent,element)
{

    /* query db to get SA for a certain Option */
    var saSEL="";
    var saALL="";
    var samap;
    var logbook="";
    if(document.getElementById("logbookname") == null) { //user is not on the new entry page, but on the reply form
        logbook = document.getElementById("replyTologbook").value;
        console.log("logbook name:"+logbook);
    } else {
       logbook=document.getElementById("logbookname").innerHTML;
       console.log("logbookname:"+logbook);
       //remove " logbook" substring from the label innerHTML text
       logbook=logbook.toString().slice(0,-8);
    }

    //tell the post to be syncronous with the rest
    $.ajaxSetup({async: false});
    $.get(contextPath+"/retrieveOptionPresetSA", { option_name: option_name, option_parent: option_parent, logbook: logbook }, function(data) {
        samap=data;
    }, 'json');
    $.ajaxSetup({async: true});
    saALL=samap.SAALL;
    saSEL=samap.SASEL;
//console.log(saSEL.length + " element "+element);
    if(saSEL.length==0){
        //if no specific SA is defined for an option keep the SA selected for MT
        $.ajaxSetup({async: false});
        $.get(contextPath + "/retrieveSAbyMT", {mt_type: option_parent, logbook: logbook}, function (data) {
	        samap = data;
	    }, 'json');
	    $.ajaxSetup({async: true});
	    saSEL = samap.SASEL;
	    if (saSEL.length == 0) {
	        return false;
	    }
    }
    var el = $("#"+element+"").multiselect();
    $("#"+element+"").find('option').each(function() {
        $(this).remove();
    });

    var lineArrayALL = saALL.toString().split(',');  // Split into lines
    for (var i = 0; i < lineArrayALL.length; i++) {

        var sa  = TrimString(lineArrayALL[i]); //remove spaces
        if(sa.toString().charAt(0)=='['){
            sa=sa.toString().slice(1,sa.length-1); //remove again []
        }
        opt = $('<option />', {
            value: sa,
            text: sa
        });
        if(saSEL != ""){
            var lineArraySEL = saSEL.toString().split(',');  // Split into lines
            for (var j = 0; j < lineArraySEL.length; j++) {
                var sasel  = TrimString(lineArraySEL[j]); //remove spaces
                if(sasel.toString().charAt(0)=='['){
                    sasel=sasel.toString().slice(1,sasel.length-1); //remove again []
                }
                if ( sa == sasel ) {
                    opt.attr('selected','selected');
                }
            }}
        opt.appendTo( el );
    }
    el.multiselect('refresh');
}
function fillPresetSubject(option_name, option_parent) {
    //keep the user input entered on the Subject field if no PresetSubject
    var presetSubject="";
    var selObj = document.getElementById('nmSubject');
    if(selObj==null) return;
    //do not keep what user typed in this case or the previous value. just remove
    if(option_name==""){
        return;
    }

    //tell the post to be synchronous with the rest
    $.ajaxSetup({async: false});
    $.get(contextPath+"/retrievePresetSubject", { option_name: option_name, option_parent: option_parent}, function(data) {
        presetSubject=data;
    }, 'text');
    $.ajaxSetup({async: true});
    if(presetSubject.length>0){
        //fill the Subject input field
        selObj.value=presetSubject;
    }
    //else keep the user input
}

function fillPresetSubOption(option_name) {
    //first need to unselect the existing selection
    var toreset = document.querySelectorAll('input[type="checkbox"]','input[type="radio"]');
    for (var i = 0; i < toreset.length; i++) {
        if(toreset[i].name == "level2mt" /*|| toreset[i].name == "level1mt"*/ ) {
            toreset[i].checked = false;
        }
    }

    var presetSubOption="";
    var arraypresetSubOption;

    $.ajaxSetup({async: false});
    $.get(contextPath+"/retrievePresetSubOption", { option_name: option_name }, function(data) {
        arraypresetSubOption=data;
    }, 'json');
    $.ajaxSetup({async: true});
    //alert(presetSubOption);
    for ( var i = 0; i < arraypresetSubOption.length; i++) {
        presetSubOption  = arraypresetSubOption[i];
        if(presetSubOption != ""){
            var lineArray = presetSubOption.toString().split(',');  // Split into lines
            for (var j = 0; j < lineArray.length; j++) {
                var sel  = TrimString(lineArray[j]); //remove spaces
                if(sel.toString().charAt(0)=='['){
                    sel=sel.toString().slice(1,sel.length-1); //remove again []
                }
            //alert(sel);
            //find in the DOM an element called 'sel' and select it
            var selector='input[value="'+sel+'"]';
            var byValue = document.querySelectorAll(selector);
            //alert("with jquery:"+byValue.length);
            for (var i = 0; i < byValue.length; i++) {
                if((byValue[i].type == "checkbox" || byValue[i].type == "radio" ) && byValue[i].value == sel) {
                    byValue[i].checked = true;
                }
            }
        }}}
}

function geOptionDefaultValue(option_name) {
    var defval="";
    $.ajaxSetup({async: false});
    $.get(contextPath+"/retrieveOptionDefaultValue", { option_name: option_name }, function(data) {
        defval=data;
    }, 'text');
    $.ajaxSetup({async: true});
    //console.log("defval "+defval);
    return defval;
}

function initEditor() {
    tinymce.init({
        selector: 'textarea',
        height: 400,
        width: "100%",
        menubar: false,
        plugins: [
        'advlist autolink lists link charmap print preview autosave anchor',
        'visualblocks insertdatetime table paste code help wordcount'
        ],
        //toolbar: 'customDateTime | undo redo restoredraft preview | formatselect bold italic | bullist numlist | removeformat | help',
        toolbar: 'customDateTime | undo redo restoredraft preview | formatselect bold italic | bullist numlist | removeformat | help table',
        //table_toolbar: 'tableprops tabledelete | tableinsertrowbefore tableinsertrowafter tabledeleterow | tableinsertcolbefore tableinsertcolafter tabledeletecol',
        browser_spellcheck:true,
        contextmenu:false,
        autosave_interval: "20s",
        autosave_restore_when_empty: false,
        autosave_retention: "60m",
        autosave_ask_before_unload: false,
        convert_urls: false,
        end_container_on_empty_block: true,
        setup: function (editor) {
            var toTimeHtml = function (date) {
                return '<time datetime="' +date.toLocaleString('en-GB') + '">[' + date.toLocaleString('en-GB') + ']</time>';
            };
            editor.ui.registry.addButton('customDateTime', {
                icon: 'insert-time',
                tooltip: 'Insert Current date and time',
                disabled: true,
                onAction: function (_) {
                    editor.insertContent(toTimeHtml(new Date()));
                },
                onSetup: function (buttonApi) {
                    var editorEventCallback = function (eventApi) {
                        buttonApi.setDisabled(eventApi.element.nodeName.toLowerCase() === 'time');
                    };
                    editor.on('NodeChange', editorEventCallback);
                    /* onSetup should always return the unbind handlers */
                    return function (buttonApi) {
                        editor.off('NodeChange', editorEventCallback);
                    };
                }
            });
        }
    });
}
/*
 * displayThread.js
 */
function show_last()
{
    i=0;
    try
    {
        var elem = document.getElementById("sec"+i.toString());
        while (elem)
        {
            display_all(i.toString(), 'none');
            i++;
            elem = document.getElementById("sec"+i.toString());
        }
        i--;
        if (i!=-1)
        {
            document.getElementById("sec"+i.toString()).style.display='block';
        }
        fill_pre_text();
    }
    catch (e)
    {
        alert(e.name+"  "+i.toString());
    }
}
function show(id)
{
    i=0;
    try
    {
        var elem = document.getElementById("sec"+i.toString());
        while (elem)
        {
            display_all(i.toString(), 'none');
            i++;
            elem = document.getElementById("sec"+i.toString());
        }
        i--;
        if ( i = id)
        {
            document.getElementById("sec"+i.toString()).style.display='block';
        }
        fill_pre_text();
    }
    catch (e)
    {
        alert(e.name+"  "+i.toString());
    }

}

function change_sect(id){
    var bl1=document.getElementById("sec"+id);
    if (bl1.style.display=='none')
    {
        bl1.style.display='block';
        //document.getElementById("pri"+id).style.display='block';
    }
    else
    {
        bl1.style.display='none';
        document.getElementById("inf"+id).style.display='none';
        //document.getElementById("pri"+id).style.display='none';
    }
}
function change_info(id)
{
    var bl1=document.getElementById("inf"+id);
    if (bl1.style.display=='none')
    {
        bl1.style.display='block';
        //document.getElementById("pri"+id).style.display='none';
    }
    else
    {
        bl1.style.display='none';
        //document.getElementById("pri"+id).style.display='block';
    }

}
function display_all(id, mod)
{
    var elem = document.getElementById("sec"+id);
    elem.style.display = mod;
    elem = document.getElementById("inf"+id);
    elem.style.display = mod;

}
function visible_all(x)
{
    i=0;
    var elem = document.getElementById("sec"+i.toString());
    while (elem)
    {
        display_all(i.toString(), x);
        i++;
        elem = document.getElementById("sec"+i.toString());
    }
}
String.prototype.stripTags = function()
{
    return this.replace(/<\/?[^>]+>/g, '');
};
function fill_pre_text()
{
    var i=0;
    var elem = document.getElementById("ptx"+i.toString());
    while (elem)
    {
        var s = document.getElementById("sec"+i.toString()).innerHTML;
        s = s.substring(s.indexOf("</div>"));
        elem.innerHTML = s.stripTags();
        i++;
        elem = document.getElementById("ptx"+i.toString());
    }
}