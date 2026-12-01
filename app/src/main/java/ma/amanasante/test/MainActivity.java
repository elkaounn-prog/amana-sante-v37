package ma.amanasante.test;

import android.Manifest;
import android.app.*;
import android.os.*;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.ImageDecoder;
import android.graphics.drawable.*;
import android.net.Uri;
import android.view.*;
import android.webkit.*;
import android.widget.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import org.json.JSONObject;

public final class MainActivity extends Activity {
 private static final String LOCAL="appassets.androidplatform.net", PATH="/application-amana/";
 private WebView web; private FrameLayout root,loader; private Drawable loadingDrawable;
 private final Handler handler=new Handler(Looper.getMainLooper());
 private Runnable loadingTask; private GeolocationPermissions.Callback geoCallback; private String geoOrigin;
 private final ExecutorService requests=new ThreadPoolExecutor(2,2,0L,TimeUnit.MILLISECONDS,new ArrayBlockingQueue<>(8));
 private boolean closed=false,firstPage=true; private int notificationId=100;
 private static String lang(String l){return l!=null&&l.matches("fr|ar|en|es|de")?l:"fr";}
 private static String service(String s){return s!=null&&s.matches("[0-7]")?s:null;}
 private static boolean local(Uri u){return u!=null&&"https".equalsIgnoreCase(u.getScheme())&&LOCAL.equalsIgnoreCase(u.getHost())&&(u.getPort()==-1||u.getPort()==443)&&u.getUserInfo()==null;}
 private static boolean appPath(Uri u){return PATH.equals(u.getPath())||"/application-amana".equals(u.getPath());}
 private String home(String l){return "https://"+LOCAL+PATH+"?lang="+lang(l);}
 @Override public void onCreate(Bundle state){super.onCreate(state);
  getWindow().setStatusBarColor(Color.WHITE);getWindow().setNavigationBarColor(Color.WHITE);getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|(Build.VERSION.SDK_INT>=26?View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR:0));
  root=new FrameLayout(this);root.setBackgroundColor(Color.WHITE);setContentView(root);
  web=new WebView(this);web.setBackgroundColor(Color.WHITE);root.addView(web,new FrameLayout.LayoutParams(-1,-1));
  loader=new FrameLayout(this);loader.setBackgroundColor(Color.WHITE);ImageView image=new ImageView(this);image.setScaleType(ImageView.ScaleType.FIT_CENTER);
  try{if(Build.VERSION.SDK_INT>=28)loadingDrawable=ImageDecoder.decodeDrawable(ImageDecoder.createSource(getAssets(),"assets/loading.gif"));else try(InputStream in=getAssets().open("assets/loading.gif")){loadingDrawable=Drawable.createFromStream(in,null);}image.setImageDrawable(loadingDrawable);}catch(IOException ignored){}
  int width=(int)(230*getResources().getDisplayMetrics().density);FrameLayout.LayoutParams il=new FrameLayout.LayoutParams(width,width,Gravity.CENTER);loader.addView(image,il);root.addView(loader,new FrameLayout.LayoutParams(-1,-1));loader.setVisibility(View.GONE);
  WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);s.setSupportMultipleWindows(false);s.setJavaScriptCanOpenWindowsAutomatically(false);s.setGeolocationEnabled(true);s.setCacheMode(WebSettings.LOAD_NO_CACHE);s.setSaveFormData(false);CookieManager.getInstance().setAcceptThirdPartyCookies(web,false);
  web.addJavascriptInterface(new NativeBridge(),"AmanaNative");
  web.setWebChromeClient(new WebChromeClient(){@Override public void onGeolocationPermissionsShowPrompt(String origin,GeolocationPermissions.Callback cb){if(!local(Uri.parse(origin))||!trusted()){cb.invoke(origin,false,false);return;}if(hasLocation()){cb.invoke(origin,true,false);return;}if(geoCallback!=null)geoCallback.invoke(geoOrigin,false,false);geoOrigin=origin;geoCallback=cb;requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.ACCESS_COARSE_LOCATION},41);}});
  web.setWebViewClient(new WebViewClient(){
   @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){Uri u=r.getUrl();if(local(u))return asset(u,r.getMethod());if(!r.isForMainFrame()&&"GET".equals(r.getMethod())&&"https".equals(u.getScheme())&&"tiles.openfreemap.org".equalsIgnoreCase(u.getHost())&&(u.getPort()==-1||u.getPort()==443)&&u.getUserInfo()==null)return null;if("https".equals(u.getScheme())&&"amana-sante.ifree.page".equalsIgnoreCase(u.getHost())&&(u.getPort()==-1||u.getPort()==443)&&"/".equals(u.getPath())&&u.getQueryParameter("rest_route")!=null&&(u.getQueryParameter("rest_route").startsWith("/amana-live/v1/")||"/amana-pharmacies/v1/list".equals(u.getQueryParameter("rest_route")))&&!r.isForMainFrame())return null;return missing();}
   @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return !r.isForMainFrame()||navigate(r.getUrl());}
   @Override public boolean shouldOverrideUrlLoading(WebView v,String u){return navigate(Uri.parse(u));}
   @Override public void onPageStarted(WebView v,String url,android.graphics.Bitmap favicon){hideLoader();if(!firstPage){loadingTask=()->{if(!closed){loader.setVisibility(View.VISIBLE);if(loadingDrawable instanceof Animatable&&(Build.VERSION.SDK_INT<26||android.animation.ValueAnimator.areAnimatorsEnabled()))((Animatable)loadingDrawable).start();}};handler.postDelayed(loadingTask,250);}firstPage=false;}
   @Override public void onPageFinished(WebView v,String url){hideLoader();}
   @Override public void onReceivedError(WebView v,WebResourceRequest r,WebResourceError e){if(r.isForMainFrame())hideLoader();}
   @Override public void onReceivedSslError(WebView v,SslErrorHandler h,android.net.http.SslError e){h.cancel();hideLoader();}
  });
  String saved=getPreferences(MODE_PRIVATE).getString("language",lang(Locale.getDefault().getLanguage()));web.loadUrl(home(saved)+(getIntent().getBooleanExtra("tracking",false)?"&tracking=1":""));
 }
 private boolean trusted(){return !closed&&web!=null&&web.getUrl()!=null&&local(Uri.parse(web.getUrl()))&&appPath(Uri.parse(web.getUrl()));}
 private boolean hasLocation(){return checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED||checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)==PackageManager.PERMISSION_GRANTED;}
 @Override public void onRequestPermissionsResult(int req,String[] permissions,int[] grants){super.onRequestPermissionsResult(req,permissions,grants);if(req==41&&geoCallback!=null){geoCallback.invoke(geoOrigin,hasLocation()&&trusted(),false);geoCallback=null;}}
 private void hideLoader(){if(loadingTask!=null){handler.removeCallbacks(loadingTask);loadingTask=null;}if(loader!=null)loader.setVisibility(View.GONE);if(loadingDrawable instanceof Animatable)((Animatable)loadingDrawable).stop();}
 private WebResourceResponse asset(Uri u,String method){if(!"GET".equals(method))return missing();String p=u.getPath(),file,mime,encoding=null;if(appPath(u)){String l=lang(u.getQueryParameter("lang")),svc=service(u.getQueryParameter("service"));file=l+"-"+(svc==null?"home":svc)+".html";mime="text/html";encoding="UTF-8";}else if(p!=null&&p.matches("/assets/((app|pharmacies|maplibre-gl)\\.(css|js)|live(-copy)?\\.js|logo\\.webp|ambulance\\.webp|doctor\\.webp|intro-(base|heart|ecg|van)\\.webp|icon-(192|512)\\.png|loading\\.gif)")){file=p.substring(1);if(p.endsWith(".css")){mime="text/css";encoding="UTF-8";}else if(p.endsWith(".js")){mime="application/javascript";encoding="UTF-8";}else mime=p.endsWith(".png")?"image/png":p.endsWith(".gif")?"image/gif":"image/webp";}else return missing();try{Map<String,String> headers=new HashMap<>();headers.put("Cache-Control","no-store");headers.put("X-Content-Type-Options","nosniff");return new WebResourceResponse(mime,encoding,200,"OK",headers,getAssets().open(file));}catch(IOException ex){return missing();}}
 private WebResourceResponse missing(){return new WebResourceResponse("text/plain","UTF-8",404,"Not Found",Collections.emptyMap(),new ByteArrayInputStream(new byte[0]));}
 private boolean navigate(Uri u){if(local(u)){if(!appPath(u))return true;getPreferences(MODE_PRIVATE).edit().putString("language",lang(u.getQueryParameter("lang"))).apply();return false;}String scheme=u.getScheme();if(scheme==null)return true;try{if("tel".equalsIgnoreCase(scheme))startActivity(new Intent(Intent.ACTION_DIAL,u));else if("https".equalsIgnoreCase(scheme)||"mailto".equalsIgnoreCase(scheme))startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(android.content.ActivityNotFoundException ignored){}return true;}
 private void deliver(String id,String page,ApiTransport.Result r){
  if(!trusted()||!page.equals(web.getUrl()))return;
  // Pass only a bounded JSON response, never HTML or an exception containing user data.
  String json="";String error=r.error;
  if(!r.body.isEmpty()&&error.isEmpty())try{json=new JSONObject(r.body).toString();}catch(Exception e){error="non_json";}
  web.evaluateJavascript("window.__amanaApiResult&&window.__amanaApiResult("+JSONObject.quote(id)+","+r.status+","+JSONObject.quote(json)+","+JSONObject.quote(error)+")",null);
 }
 private class NativeBridge{
  @JavascriptInterface public void request(String id,String route,String body){
   if(id==null||!id.matches("[a-f0-9]{32}")||(!"book".equals(route)&&!"track".equals(route))||body==null||body.length()>12000)return;
   runOnUiThread(()->{if(!trusted())return;String page=web.getUrl();try{
    requests.execute(()->{ApiTransport.Result r=ApiTransport.request(route,body);runOnUiThread(()->deliver(id,page,r));});
   }catch(RejectedExecutionException e){deliver(id,page,new ApiTransport.Result(0,"","busy"));}});
  }

  @JavascriptInterface public void haptic(boolean confirmation){runOnUiThread(()->{if(trusted()&&web!=null)web.performHapticFeedback(confirmation&&Build.VERSION.SDK_INT>=30?HapticFeedbackConstants.CONFIRM:HapticFeedbackConstants.VIRTUAL_KEY);});}
  @JavascriptInterface public void permission(){runOnUiThread(()->{if(trusted()&&Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},42);});}
  @JavascriptInterface public void notify(String title,String text){runOnUiThread(()->{if(!trusted()||title==null||title.length()>100||text==null||text.length()>160)return;if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)return;NotificationManager nm=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);if(Build.VERSION.SDK_INT>=26)nm.createNotificationChannel(new NotificationChannel("amana_updates","AMANA — Suivi",NotificationManager.IMPORTANCE_DEFAULT));Intent i=new Intent(MainActivity.this,MainActivity.class).putExtra("tracking",true).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP);PendingIntent pi=PendingIntent.getActivity(MainActivity.this,0,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(MainActivity.this,"amana_updates"):new Notification.Builder(MainActivity.this);b.setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle(title).setContentText(text).setSubText("AMANA SANTÉ").setLargeIcon(android.graphics.BitmapFactory.decodeResource(getResources(),R.drawable.amana_icon)).setVisibility(Notification.VISIBILITY_PRIVATE).setAutoCancel(true).setColor(0xff005581).setContentIntent(pi);nm.notify(++notificationId,b.build());});}
 }
 @Override protected void onNewIntent(Intent i){super.onNewIntent(i);setIntent(i);if(i.getBooleanExtra("tracking",false))web.loadUrl(home(getPreferences(MODE_PRIVATE).getString("language","fr"))+"&tracking=1");}
 @Override public void onBackPressed(){Uri u=Uri.parse(web.getUrl()==null?home("fr"):web.getUrl());if(u.getQueryParameter("service")!=null||u.getQueryParameter("tracking")!=null){web.loadUrl(home(u.getQueryParameter("lang")));return;}super.onBackPressed();}
 @Override protected void onDestroy(){closed=true;requests.shutdownNow();hideLoader();if(geoCallback!=null)geoCallback.invoke(geoOrigin,false,false);web.removeJavascriptInterface("AmanaNative");root.removeView(web);web.destroy();super.onDestroy();}
}
