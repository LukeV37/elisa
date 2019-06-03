<%@ include file="/WEB-INF/jsp/include.jsp" %><%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%><%@ page import="org.json.*"%><%@ page import="java.util.List"%><%@ page import="atlas.tdaq.elisa.model.Entry"%><%@ page import="atlas.tdaq.elisa.model.Attachment"%><%@ page import="java.util.Arrays"%><%@ page import="java.util.Iterator"%><%@ page import="java.util.ArrayList"%><c:set var="displayDetailsEntry" value="${entry}" scope="request"/><%
  Entry entr= (Entry)request.getAttribute("displayDetailsEntry");
    
  JSONObject obj = new JSONObject();
  obj.put("body",entr.getBody());
  
  JSONArray filenames = new JSONArray();
  JSONArray attachIDs = new JSONArray();
  List<Attachment> l=entr.getAttachmentData();
  for (Iterator<Attachment> it=l.iterator();it.hasNext(); ){
  	Attachment a=(Attachment)it.next();
  	filenames.put(a.getFileName());
  	attachIDs.put(a.getID());
  }
  obj.put("attach_filename",filenames);
  obj.put("attach_ID",attachIDs);
  
  //System.out.print(obj);
  out.print(obj);
%>