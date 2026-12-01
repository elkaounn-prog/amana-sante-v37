package ma.amanasante.test;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import javax.net.ssl.*;

// Fixed AMANA REST endpoints, standard HTTPS verification, no cookies or redirects.
final class ApiTransport {
 static final String BASE="https://amana-sante.ifree.page/?rest_route=/amana-live/v1/";
 static final class Result {
  final int status; final String body,error;
  Result(int status,String body,String error){this.status=status;this.body=body;this.error=error;}
 }
 static Result request(String route,String body){
  if(!("book".equals(route)||"track".equals(route))||body==null)return new Result(0,"","invalid_request");
  byte[] bytes=body.getBytes(StandardCharsets.UTF_8);
  if(bytes.length>12000)return new Result(0,"","invalid_request");
  HttpsURLConnection c=null;
  try{
   c=(HttpsURLConnection)new URL(BASE+route).openConnection();
   c.setInstanceFollowRedirects(false);c.setConnectTimeout(10000);c.setReadTimeout(12000);
   c.setUseCaches(false);c.setRequestMethod("POST");c.setDoOutput(true);
   c.setRequestProperty("Content-Type","application/json; charset=utf-8");
   c.setRequestProperty("Accept","application/json");c.setFixedLengthStreamingMode(bytes.length);
   try(OutputStream out=c.getOutputStream()){out.write(bytes);}
   int status=c.getResponseCode();
   if(status>=300&&status<400)return new Result(status,"","redirect");
   InputStream raw=status>=400?c.getErrorStream():c.getInputStream();
   if(raw==null)return new Result(status,"","");
   try(InputStream in=raw;ByteArrayOutputStream out=new ByteArrayOutputStream()){
    byte[] buffer=new byte[4096];int count,total=0;
    while((count=in.read(buffer))!=-1){total+=count;if(total>65536)return new Result(status,"","response_too_large");out.write(buffer,0,count);}
    return new Result(status,new String(out.toByteArray(),StandardCharsets.UTF_8),"");
   }
  }catch(SocketTimeoutException e){return new Result(0,"","timeout");}
  catch(SSLException e){return new Result(0,"","tls");}
  catch(IOException e){return new Result(0,"","network");}
  finally{if(c!=null)c.disconnect();}
 }
}
