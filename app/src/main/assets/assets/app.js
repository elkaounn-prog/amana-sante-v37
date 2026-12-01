'use strict';
const params=new URLSearchParams(location.search);
const search=document.getElementById('search');
if(search){const norm=s=>s.normalize('NFD').replace(/\p{Diacritic}/gu,'').toLocaleLowerCase();search.addEventListener('input',()=>{let n=0;document.querySelectorAll('[data-name]').forEach(el=>{el.hidden=!norm(el.dataset.name).includes(norm(search.value.trim()));if(!el.hidden)n++;});for(const [grid,heading] of [['primary-grid','primary-heading'],['service-grid','other-heading']]){const g=document.getElementById(grid);const empty=![...g.children].some(x=>!x.hidden);g.hidden=empty;document.getElementById(heading).hidden=empty;}document.getElementById('no-results').hidden=n!==0;});}
const form=document.getElementById('booking');
if(form){const dt=document.getElementById('datetime');const fields=[...dt.querySelectorAll('input')];const update=()=>{const later=form.querySelector('[name=when]:checked')?.value==='later';dt.hidden=!later;fields.forEach(e=>{e.required=later;e.disabled=!later;if(!later)e.value='';});};form.querySelectorAll('[name=when]').forEach(e=>e.addEventListener('change',update));update();form.addEventListener('submit',()=>{form.querySelector('[type=submit]').disabled=true;});window.addEventListener('pageshow',()=>{form.querySelector('[type=submit]').disabled=false;});}
let pending=null;const button=document.getElementById('install-button');if(button){window.addEventListener('beforeinstallprompt',e=>{e.preventDefault();pending=e;button.hidden=false;});button.addEventListener('click',async()=>{if(!pending)return;await pending.prompt();pending=null;button.hidden=true;});window.addEventListener('appinstalled',()=>{button.hidden=true;pending=null;});}
// Approved animation: original bitmap layers and exact motion from the validated preview.
const launch=document.getElementById('amana-launch');
const reduced=matchMedia('(prefers-reduced-motion: reduce)').matches;
async function startOriginalIntro(){
 const root=document.documentElement;
 const arrive=()=>{clearTimeout(window.ampwaIntroWatchdog);root.classList.remove('intro-pending','intro-playing');document.body.classList.add('app-arriving');};
 const skip=()=>{if(launch)launch.hidden=true;arrive();};
 // Only animate when the synchronous head bootstrap covered the first paint.
 if(!launch||!root.classList.contains('intro-pending')||location.hash||params.has('amana_result')||reduced){skip();return;}
 try{sessionStorage.setItem('amana-intro-v32','1');}catch{}
 const layers=[...launch.querySelectorAll('.intro-layer')];
 let interrupted=false;
 const interrupt=()=>{interrupted=true;skip();};
 launch.addEventListener('pointerdown',interrupt,{once:true,passive:true});
 document.addEventListener('keydown',interrupt,{once:true});
 const ready=await Promise.race([Promise.all(layers.map(img=>img.decode())).then(()=>true).catch(()=>false),new Promise(resolve=>setTimeout(()=>resolve(false),1500))]);
 launch.removeEventListener('pointerdown',interrupt);document.removeEventListener('keydown',interrupt);
 if(!ready||interrupted||document.hidden||!root.classList.contains('intro-pending')){skip();return;}
 clearTimeout(window.ampwaIntroWatchdog);root.classList.add('intro-playing');
 const heart=document.getElementById('intro-heart'),ecg=document.getElementById('intro-ecg'),van=document.getElementById('intro-van'),final=document.getElementById('intro-final'),bar=document.getElementById('intro-progress-bar');
 const clamp=x=>Math.min(1,Math.max(0,x));const ease=x=>1-Math.pow(1-clamp(x),3);
 let closed=false,raf=0,timer=0;
 function close(){if(closed)return;closed=true;cancelAnimationFrame(raf);clearTimeout(timer);document.removeEventListener('keydown',close);launch.removeEventListener('pointerdown',close);launch.classList.add('is-leaving');arrive();setTimeout(()=>{launch.hidden=true;},180);}
  launch.addEventListener('pointerdown',close,{once:true,passive:true});document.addEventListener('keydown',close,{once:true});
 const start=performance.now();
 function tick(now){if(closed)return;let t=Math.min(3,(now-start)/1000);let pulse=(c,w)=>Math.exp(-Math.pow((t-c)/w,2));heart.style.transform=`scale(${1+.055*pulse(.48,.12)+.035*pulse(.77,.11)})`;ecg.style.clipPath=`inset(0 ${100-(39+36*ease((t-.65)/1.05))}% 0 0)`;van.style.opacity=clamp((t-1.25)/.33);van.style.transform=`translateX(${5*(1-ease((t-1.25)/.85))}%)`;final.style.opacity=t>=2.35?1:0;bar.style.width=100*t/3+'%';if(t<3)raf=requestAnimationFrame(tick);else close();}
 raf=requestAnimationFrame(tick);timer=setTimeout(close,3000);
}
startOriginalIntro().catch(()=>{clearTimeout(window.ampwaIntroWatchdog);document.documentElement.classList.remove('intro-pending','intro-playing');if(launch)launch.hidden=true;});

// Local connectivity indication; internet access is not a guarantee of server availability.
const hint=document.getElementById('offline-hint');
function networkHint(){if(hint){hint.hidden=navigator.onLine;}}
window.addEventListener('online',networkHint);window.addEventListener('offline',networkHint);networkHint();
if(params.has('connection_error')&&document.getElementById('connection-error')){document.getElementById('connection-error').hidden=false;}
if(!launch||launch.hidden||!document.documentElement.classList.contains('intro-pending'))document.body.classList.add('app-arriving');


// V3.5: short, local-only micro-interactions; never delay navigation.
(()=>{'use strict';
 const reduce=matchMedia('(prefers-reduced-motion: reduce)');
 const pulse=el=>{if(reduce.matches||!el)return;el.classList.remove('motion-touch');void el.offsetWidth;el.classList.add('motion-touch');};
 document.addEventListener('pointerdown',e=>{const el=e.target.closest('.primary,.service,.cta,.precise,nav a,.back,.language,.choice');if(el&&!el.matches(':disabled'))pulse(el);},{passive:true});
 document.addEventListener('animationend',e=>{if(e.animationName.startsWith('am-touch'))e.target.closest('.motion-touch')?.classList.remove('motion-touch');});
 document.addEventListener('click',e=>{const el=e.target.closest('.primary,.service,.precise,nav a,.back,.language,.choice');if(el&&!el.matches(':disabled')){try{window.AmanaNative?.haptic(false)}catch{}}});
 const menu=document.querySelector('.language-menu');
 if(menu){document.addEventListener('pointerdown',e=>{if(menu.open&&!menu.contains(e.target))menu.open=false;},{passive:true});menu.addEventListener('keydown',e=>{if(e.key==='Escape'){menu.open=false;menu.querySelector('summary').focus()}});}
})();
