import{G as e,Jn as t,Kn as n,cr as r,or as i}from"./matchScore-CkEu-W0x.js";import{Bo as a,D as o,Da as s,F as c,Lr as l,Z as u,Zr as d,an as f,li as p,pn as m,r as h,to as g}from"./lucide-icons-BUtjWtyt.js";import{$n as _,$t as v,Bn as y,Bt as b,En as x,Gt as S,It as C,Jt as w,Mt as T,Qn as E,Qt as D,Sn as ee,Tn as te,Ut as ne,Vt as O,Wt as re,Xn as ie,Xt as k,Yt as ae,Zn as oe,_n as A,an as se,cn as ce,en as le,fn as ue,gn as de,hr as fe,ln as pe,mr as me,nn as he,nr as ge,on as _e,pn as ve,pr as ye,qt as be,rn as xe,sn as j,tn as Se,un as Ce,wn as we,yn as Te}from"./noLyricLines-BKI3KXEv.js";import{B as Ee,H as M,J as De,W as Oe,dt as ke,lt as Ae,st as je,ut as Me}from"./motionSignals-Bz-B0jGP.js";function Ne(...e){let t=!Array.isArray(e[0]),n=t?0:-1,r=e[0+n],i=e[1+n],a=e[2+n],o=e[3+n],s=ge(i,a,o);return t?s(r):s}var Pe=new Set,Fe=({timestamp:e})=>{Pe.forEach(t=>t.tick(e))},Ie=class extends ie{constructor(e){super(),this.state=`idle`,this.startTime=0,this.currentTime=0,this.started=!1,this.hasNextTarget=!1,this.nextTarget=0,this.stop=()=>{this.state!==`idle`&&(this.teardown(),this.options.onStop?.())},this.options=e,oe(e),this.factory=e.type||_,this.generator=this.factory(e);let{driver:t}=e;t&&(this.driver=t(e=>this.tick(e))),this.startTime=this.now(),this.state=`running`,this.driver?this.driver.start():(Pe.size||ke.update(Fe,!0),Pe.add(this))}setTarget(e,t){this.nextTarget=e,this.nextVelocity=t,this.hasNextTarget=!0}retarget(e,t){let{options:n,generator:r}=this;n.keyframes=e,n.velocity=t,this.startTime=this.now(),this.currentTime=0,r.retarget?r.retarget(e,t):this.generator=this.factory(n)}tick(e){let{options:t,hasNextTarget:n}=this,{delay:r=0,onUpdate:i,onPlay:a}=t,o=Math.round(e-this.startTime)-r,s=this.currentTime=Math.max(0,o),c=this.generator.next(s),l=o<0?t.keyframes[0]:c.value;if(n){this.hasNextTarget=!1;let{keyframes:e}=t;e[0]=l,e[1]=this.nextTarget,this.retarget(e,this.nextVelocity??this.getGeneratorVelocity())}(n||!this.started)&&(this.started=!0,a?.()),this.state===`running`&&(i?.(l),c.done&&o>=0&&!n&&!this.hasNextTarget&&this.state===`running`&&(this.notifyFinished(),this.teardown(),this.state=`finished`,t.onComplete?.()))}getGeneratorVelocity(){return E(this.generator,this.currentTime,this.options.velocity)}now(){return this.driver?this.driver.now():Ae.now()}teardown(){this.state=`idle`,this.driver?this.driver.stop():(Pe.delete(this),Pe.size||Me(Fe))}};function Le(e,t,n={}){let r=e.get(),i=null,a,o=typeof r==`string`?r.replace(/[\d.-]/g,``):void 0,s=e=>a(o?e+o:e),c=()=>e.events.animationStart?.notify(),l=()=>{i&&=(i.stop(),null),e.animation=void 0};if(e.attach((t,r)=>{a=r;let o=ze(t);if(i?.state===`running`){i.setTarget(o,n.velocity);return}let u=ze(e.get()),d=i?i.getGeneratorVelocity():e.getVelocity();if(l(),u===o)return;let f=i=new Ie({keyframes:[u,o],velocity:d,type:`spring`,restDelta:.001,restSpeed:.01,...n,onUpdate:s,onPlay:c});e.animation=f,f.then(()=>{i===f&&(i=null,e.animation=void 0,e.events.animationComplete?.notify())})},l),y(t)){let r=n.skipInitialAnimation===!0,i=t.on(`change`,t=>{r?(r=!1,e.jump(Re(t,o),!1)):e.set(Re(t,o))}),a=e.on(`destroy`,i);return()=>{i(),a()}}return l}function Re(e,t){return t?e+t:e}function ze(e){return typeof e==`number`?e:parseFloat(e)}var N=r(a(),1);function Be(e,t){let n=ee(t()),r=()=>n.set(t());return r(),ye(()=>{let t=()=>ke.preRender(r,!1,!0),n=e.map(e=>e.on(`change`,t));return()=>{n.forEach(e=>e()),Me(r)}}),n}function Ve(e){je.current=[],e();let t=Be(je.current,e);return je.current=void 0,t}function He(e,t,n,r){if(typeof e==`function`)return Ve(e);if(n!==void 0&&!Array.isArray(n)&&typeof t!=`function`)return We(e,t,n,r);let i=typeof t==`function`?t:Ne(t,n,r),a=Array.isArray(e)?Ue(e,i):Ue([e],([e])=>i(e)),o=Array.isArray(e)?void 0:e.accelerate;return o&&!o.isTransformed&&typeof t!=`function`&&Array.isArray(n)&&r?.clamp!==!1&&(a.accelerate={...o,times:t,keyframes:n,isTransformed:!0,...r?.ease?{ease:r.ease}:{}}),a}function Ue(e,t){let n=me(()=>[]);return Be(e,()=>{n.length=0;let r=e.length;for(let t=0;t<r;t++)n[t]=e[t].get();return t(n)})}function We(e,t,n,r){let i=me(()=>Object.keys(n)),a=me(()=>({}));for(let o of i)a[o]=He(e,t,n[o],r);return a}function Ge(e,t={}){let{isStatic:n}=(0,N.useContext)(x),r=()=>y(e)?e.get():e;if(n)return He(r);let i=ee(r());return(0,N.useInsertionEffect)(()=>Le(i,e,t),[i,JSON.stringify(t)]),i}function Ke(e,t={}){return Ge(e,{type:`spring`,...t})}var P=fe(),qe=e=>e,Je=({onClick:e,label:t,title:n,isDaylight:r})=>(0,P.jsx)(`button`,{type:`button`,onClick:e,className:`h-6 rounded-md px-1.5 text-[10px] font-bold transition-all ${r?`bg-white shadow-sm hover:bg-white/90`:`bg-white/20 shadow-sm hover:bg-white/30`}`,title:n,"aria-label":n,children:t}),Ye=({active:e,onToggle:t,label:n,theme:r,children:i})=>(0,P.jsx)(`button`,{type:`button`,onClick:t,className:`flex h-6 w-6 items-center justify-center rounded-md transition-all ${e?``:`opacity-40 hover:opacity-100`}`,style:e?{color:r.accentColor}:void 0,title:n,"aria-label":n,"aria-pressed":e,children:i}),F=({label:e,description:t,checked:n,onChange:r,theme:i})=>(0,P.jsxs)(`div`,{className:`flex items-center justify-between gap-4`,children:[(0,P.jsxs)(`div`,{className:`space-y-1`,children:[(0,P.jsx)(`div`,{className:`text-sm font-medium`,style:{color:i.primaryColor},children:e}),t&&(0,P.jsx)(`div`,{className:`max-w-[320px] text-xs opacity-70`,style:{color:i.secondaryColor},children:t})]}),(0,P.jsx)(`button`,{type:`button`,"aria-pressed":n,disabled:!r,onClick:()=>r?.(!n),className:`h-6 w-12 shrink-0 rounded-full p-1 transition-colors disabled:opacity-45`,style:{backgroundColor:n?i.secondaryColor:A(i.secondaryColor,.18)},children:(0,P.jsx)(`div`,{className:`h-4 w-4 rounded-full shadow-sm transition-transform ${n?`translate-x-6`:`translate-x-0`}`,style:{backgroundColor:i.backgroundColor}})})]}),Xe=({config:e,actions:t,t:n,theme:r,controlCardBg:i,rangeInputClass:a,onSliderPointerDown:o,onSliderCommit:s})=>{let c=e?.common,l=t?.common,u=A(r.secondaryColor,.16),d=c?.opacity??.75;return(0,P.jsxs)(P.Fragment,{children:[(0,P.jsxs)(`div`,{className:`rounded-[24px] border p-4 space-y-4`,style:{backgroundColor:i,borderColor:u},children:[(0,P.jsx)(F,{label:n(`options.disableVisualizerVignette`),description:n(`options.disableVisualizerVignetteDesc`),checked:c?.disableVignette??!1,onChange:l?.onDisableVignetteChange,theme:r}),(0,P.jsx)(F,{label:n(`options.disableVisualizerGeometricBackground`),description:n(`options.disableVisualizerGeometricBackgroundDesc`),checked:c?.disableGeometricBackground??!1,onChange:l?.onDisableGeometricChange,theme:r})]}),(0,P.jsx)(`div`,{className:`rounded-[24px] border p-4 space-y-4`,style:{backgroundColor:i,borderColor:u},children:(0,P.jsxs)(`div`,{className:`space-y-2`,children:[(0,P.jsx)(`div`,{className:`text-sm font-medium`,style:{color:r.primaryColor},children:n(`options.previewCoverBackgroundSettings`)}),(0,P.jsx)(`div`,{className:`text-xs opacity-70`,style:{color:r.secondaryColor},children:n(`options.previewCoverBackgroundSettingsDesc`)}),(0,P.jsx)(F,{label:n(`theme.addCoverColor`),description:n(`options.coverColorBackgroundDesc`),checked:c?.useCoverColorBg??!1,onChange:l?.onCoverColorChange,theme:r}),(0,P.jsxs)(`div`,{className:`flex items-center justify-between text-sm`,style:{color:r.primaryColor},children:[(0,P.jsx)(`span`,{children:n(`options.previewCoverBackgroundOpacity`)}),(0,P.jsxs)(`span`,{className:`font-mono opacity-70`,style:{color:r.secondaryColor},children:[Math.round(d*100),`%`]})]}),(0,P.jsx)(`input`,{type:`range`,min:`0`,max:`1`,step:`0.05`,value:d,onChange:e=>l?.onOpacityChange?.(Number(e.target.value)),onPointerDown:o,onPointerUp:s,className:a})]})})]})},I=24,Ze=96,Qe=()=>{if(typeof navigator>`u`)return!1;let e=navigator.userAgent,t=/iPad|iPhone|iPod/i.test(e)||navigator.platform===`MacIntel`&&navigator.maxTouchPoints>1,n=/WebKit/i.test(e),r=/CriOS|FxiOS|EdgiOS|OPiOS|DuckDuckGo|YaBrowser|GSA/i.test(e);return t&&n&&!r},$e=e=>new Promise(t=>{if(typeof document>`u`){t(null);return}let n=new Image;n.crossOrigin=`anonymous`,n.decoding=`async`,n.onload=()=>{try{let e=document.createElement(`canvas`),r=document.createElement(`canvas`);e.width=I,e.height=I,r.width=Ze,r.height=Ze;let i=e.getContext(`2d`),a=r.getContext(`2d`);if(!i||!a){t(null);return}let o=n.naturalWidth||n.width,s=n.naturalHeight||n.height,c=Math.min(o,s),l=Math.max(0,(o-c)/2),u=Math.max(0,(s-c)/2);i.imageSmoothingEnabled=!0,i.imageSmoothingQuality=`high`,i.drawImage(n,l,u,c,c,0,0,I,I),a.imageSmoothingEnabled=!0,a.imageSmoothingQuality=`high`,a.globalAlpha=1,a.drawImage(e,0,0,I,I,0,0,Ze,Ze),[{x:-8,y:-8,size:112,alpha:.22},{x:6,y:0,size:Ze,alpha:.14},{x:0,y:6,size:Ze,alpha:.14}].forEach(({x:t,y:n,size:r,alpha:i})=>{a.globalAlpha=i,a.drawImage(e,0,0,I,I,t,n,r,r)}),a.globalAlpha=1,t(r.toDataURL(`image/jpeg`,.72))}catch(e){console.warn(`[FluidBackground] Failed to build soft focus cover`,e),t(null)}},n.onerror=()=>t(null),n.src=e}),et=384,tt=(e,t)=>new Promise(n=>{if(typeof document>`u`){n(null);return}let r=new Image;r.crossOrigin=`anonymous`,r.decoding=`async`,r.onload=()=>{try{let e=r.naturalWidth||r.width,i=r.naturalHeight||r.height;if(!e||!i){n(null);return}let a=Math.min(1,t/Math.max(e,i)),o=Math.max(1,Math.round(e*a)),s=Math.max(1,Math.round(i*a)),c=document.createElement(`canvas`);c.width=o,c.height=s;let l=c.getContext(`2d`);if(!l){n(null);return}l.imageSmoothingEnabled=!0,l.imageSmoothingQuality=`high`,l.drawImage(r,0,0,o,s),n(c.toDataURL(`image/jpeg`,.82))}catch(e){console.warn(`[FluidBackground] Failed to downscale cover`,e),n(null)}},r.onerror=()=>n(null),r.src=e}),nt=(0,N.memo)(({coverUrl:e,theme:n})=>{let r=(0,N.useMemo)(Qe,[]),[i,a]=(0,N.useState)(null);(0,N.useEffect)(()=>{let t=!1;return!r||!e?(a(null),()=>{t=!0}):(a(null),$e(e).then(e=>{t||a(e)}),()=>{t=!0})},[e,r]);let o=(0,N.useRef)(0),[s,c]=(0,N.useState)([]),[l,u]=(0,N.useState)(()=>new Set);(0,N.useEffect)(()=>{if(r)return;if(!e){c([]);return}let t=!1;return tt(e,et).then(n=>{if(t)return;let r=n??e;c(t=>{let n=t[t.length-1];return n&&n.sourceCover===e?t:(o.current+=1,[...n?[n]:[],{url:r,sourceCover:e,key:o.current}])})}),()=>{t=!0}},[e,r]);let d=(0,N.useCallback)(e=>{u(t=>t.has(e)?t:new Set(t).add(e))},[]),f=r?i??e??null:null,p=r&&!!i,m=(0,N.useMemo)(()=>r?{transform:`scale(${p?1.28:1.2}) translateZ(0)`,opacity:p?.94:.3,willChange:`transform, opacity`,backfaceVisibility:`hidden`,WebkitBackfaceVisibility:`hidden`}:{filter:`blur(40px)`,transform:`scale(1.5) translateZ(0)`,opacity:1,willChange:`transform, opacity, filter`,backfaceVisibility:`hidden`,WebkitBackfaceVisibility:`hidden`},[r,p]);return(0,P.jsxs)(`div`,{className:`absolute inset-0 w-full h-full overflow-hidden pointer-events-none z-0`,style:{isolation:`isolate`,contain:`paint`,transform:`translateZ(0)`},children:[e?(0,P.jsxs)(P.Fragment,{children:[r?(0,P.jsx)(`img`,{src:f??e,alt:``,"aria-hidden":`true`,draggable:!1,decoding:`async`,className:`absolute inset-0 w-full h-full object-cover transition-opacity duration-700 ease-out`,style:m}):s.map((e,n)=>{let r=n===s.length-1,i=l.has(e.key);return(0,P.jsx)(we.div,{className:`absolute inset-0 w-full h-full`,style:{willChange:`opacity`},initial:{opacity:+!r},animate:{opacity:r&&!i?0:1},transition:{duration:1.5,ease:`easeInOut`},onAnimationComplete:()=>{r&&i&&(c(t=>t.filter(t=>t.key===e.key)),u(t=>t.has(e.key)?new Set([e.key]):t))},children:(0,P.jsx)(`img`,{src:e.url,alt:``,"aria-hidden":`true`,draggable:!1,decoding:`async`,className:`absolute inset-0 w-full h-full object-cover`,style:m,ref:n=>{n&&!l.has(e.key)&&n.decode().then(()=>t(()=>d(e.key))).catch(()=>d(e.key))},onError:()=>{c(t=>t.length>1?t.filter(t=>t.key!==e.key):t)}})},e.key)}),r&&(0,P.jsxs)(P.Fragment,{children:[!p&&(0,P.jsx)(`img`,{src:e,alt:``,"aria-hidden":`true`,draggable:!1,decoding:`async`,className:`absolute inset-0 w-full h-full object-cover`,style:{transform:`scale(1.36) translateZ(0)`,opacity:.12,willChange:`transform, opacity`,backfaceVisibility:`hidden`,WebkitBackfaceVisibility:`hidden`}}),(0,P.jsx)(`div`,{className:`absolute inset-0 w-full h-full`,style:{backgroundColor:n.backgroundColor,opacity:.28}}),(0,P.jsx)(`div`,{className:`absolute inset-0 w-full h-full`,style:{background:`radial-gradient(circle at 20% 20%, ${n.accentColor}55 0%, transparent 42%), radial-gradient(circle at 80% 28%, ${n.secondaryColor}50 0%, transparent 44%), radial-gradient(circle at 50% 78%, ${n.primaryColor}28 0%, transparent 52%)`,opacity:p?.52:.7}})]})]}):(0,P.jsx)(`div`,{className:`absolute inset-0 w-full h-full transition-colors duration-1000`,style:{backgroundColor:n.backgroundColor,opacity:.8}}),(0,P.jsx)(`div`,{className:`absolute inset-0 w-full h-full`,style:{background:`linear-gradient(to bottom right, ${n.primaryColor}, transparent, ${n.secondaryColor})`,opacity:r?.2:.4,mixBlendMode:r?`normal`:`overlay`}})]})},(e,t)=>{if(e.coverUrl!==t.coverUrl)return!1;let n=e.theme,r=t.theme;return n.backgroundColor===r.backgroundColor&&n.primaryColor===r.primaryColor&&n.secondaryColor===r.secondaryColor}),rt=e=>{let t=e?.join(`
`)??``;return(0,N.useEffect)(()=>{t&&ue(t.split(`
`))},[t]),(0,N.useSyncExternalStore)(de,pe,pe)},it=e=>{switch(e.type){case`circle`:return`bass`;case`square`:return`lowMid`;case`triangle`:return`mid`;case`cross`:return`treble`;case`icon`:return`vocal`;default:return`default`}},at=e=>e===`triangle`?`polygon(50% 0%, 0% 100%, 100% 100%)`:e===`cross`?`polygon(20% 0%, 0% 20%, 30% 50%, 0% 80%, 20% 100%, 50% 70%, 80% 100%, 100% 80%, 70% 50%, 100% 20%, 80% 0%, 50% 30%)`:`none`,ot=(e,t)=>{let n=(e.type===`circle`||e.type===`square`)&&!e.filled;return{left:`${e.initialX}%`,top:`${e.initialY}%`,width:e.size,height:e.size,border:n?`1px solid ${t.secondaryColor}`:`none`,backgroundColor:n?`transparent`:t.secondaryColor,borderRadius:e.type===`circle`?`50%`:`0%`,opacity:e.opacity,clipPath:at(e.type)}},st=({disabled:e=!1})=>e?null:(0,P.jsx)(`div`,{className:`absolute inset-0 pointer-events-none`,style:{background:`radial-gradient(circle, transparent 40%, rgba(0,0,0,0.6) 100%)`}}),ct=({theme:e,shapes:t,particles:n,hideShapes:r,disableVignette:i})=>(0,P.jsxs)(`div`,{className:`absolute inset-0`,children:[!r&&(0,P.jsxs)(P.Fragment,{children:[t.map(t=>{if(t.type===`icon`&&t.iconName){if(Ce(t.iconName)===`loading`)return null;let n=ve(t.iconName);if(n)return(0,P.jsx)(`div`,{className:`absolute flex items-center justify-center`,style:{left:`${t.initialX}%`,top:`${t.initialY}%`,width:t.size,height:t.size,color:e.secondaryColor,opacity:t.opacity,transform:`rotate(${t.initialRotation}deg)`},children:(0,P.jsx)(n,{size:t.size,strokeWidth:1,absoluteStrokeWidth:!0})},t.id)}return(0,P.jsx)(`div`,{className:`absolute`,style:{...ot(t,e),transform:`rotate(${t.initialRotation}deg)`}},t.id)}),n.map(t=>(0,P.jsx)(`div`,{className:`absolute rounded-full`,style:{backgroundColor:e.accentColor,width:t.size,height:t.size,left:`${t.left}%`,top:`${t.top}%`,opacity:t.opacity}},`p-${t.id}`))]}),(0,P.jsx)(st,{disabled:i})]}),lt=({theme:e,audioPower:t,audioBands:n,shapes:r,particles:i,hideShapes:a,disableVignette:o})=>{let s=e=>He(Ke(e||t,{stiffness:300,damping:30}),[10,200],[.95,1.45]),c={bass:s(n?.bass),lowMid:s(n?.lowMid),mid:s(n?.mid),vocal:s(n?.vocal),treble:s(n?.treble),default:s(t)};return(0,P.jsxs)(`div`,{className:`absolute inset-0`,children:[!a&&(0,P.jsxs)(P.Fragment,{children:[r.map(t=>{if(t.type===`icon`&&t.iconName){if(Ce(t.iconName)===`loading`)return null;let n=ve(t.iconName);if(n)return(0,P.jsx)(we.div,{className:`absolute flex items-center justify-center`,style:{left:`${t.initialX}%`,top:`${t.initialY}%`,width:t.size,height:t.size,color:e.secondaryColor,scale:c.vocal},animate:{y:t.reverse?[-30,30,-30]:[30,-30,30],x:t.reverse?[15,-15,15]:[-15,15,-15],rotate:[t.initialRotation,t.initialRotation+360],opacity:[0,t.opacity*3,0]},transition:{duration:t.duration,repeat:1/0,ease:`linear`,delay:t.delay,opacity:{duration:t.duration*.5,repeat:1/0,ease:`easeInOut`,delay:t.delay}},children:(0,P.jsx)(n,{size:t.size,strokeWidth:1,absoluteStrokeWidth:!0})},t.id)}return(0,P.jsx)(we.div,{className:`absolute`,style:{...ot(t,e),scale:c[it(t)]},animate:{y:t.reverse?[-30,30,-30]:[30,-30,30],x:t.reverse?[15,-15,15]:[-15,15,-15],rotate:[t.initialRotation,t.initialRotation+360]},transition:{duration:t.duration,repeat:1/0,ease:`linear`,delay:t.delay}},t.id)}),i.map(t=>(0,P.jsx)(we.div,{className:`absolute rounded-full`,style:{backgroundColor:e.accentColor,width:t.size,height:t.size,left:`${t.left}%`,top:`${t.top}%`,opacity:t.opacity},animate:{y:[0,-100],opacity:[0,t.opacity,0]},transition:{duration:t.duration,repeat:1/0,ease:`linear`,delay:t.delay}},`p-${t.id}`))]}),(0,P.jsx)(st,{disabled:o})]})},ut=({theme:e,audioPower:t,audioBands:n,seed:r,hideShapes:i=!1,disableVignette:a=!1,paused:o=!1})=>{rt(e.lyricsIcons);let s=(0,N.useMemo)(()=>{let t=[`circle`,`square`,`triangle`,`cross`],n=e.lyricsIcons||[],r=0;return Array.from({length:15}).map((e,i)=>{let a=n.length>0&&Math.random()>.7&&r<6;a&&(r+=1);let o=a?n[Math.floor(Math.random()*n.length)]:null;return{id:i,type:a?`icon`:t[Math.floor(Math.random()*t.length)],iconName:o,initialX:Math.random()*100,initialY:Math.random()*100,size:40+Math.random()*100,duration:a?20+Math.random()*20:30+Math.random()*30,delay:Math.random()*5,opacity:.11+Math.random()*.08,reverse:Math.random()>.5,filled:Math.random()<.3,initialRotation:Math.random()*360}})},[e.lyricsIcons,r]),c=(0,N.useMemo)(()=>Array.from({length:20}).map((e,t)=>({id:t,size:Math.random()*4+1,left:Math.random()*100,top:Math.random()*100,opacity:Math.random()*.3,duration:15+Math.random()*20,delay:Math.random()*10})),[r]);return(0,P.jsx)(we.div,{className:`absolute inset-0`,initial:{opacity:0},animate:{opacity:1},exit:{opacity:0},transition:{duration:.6,ease:`easeInOut`},children:o?(0,P.jsx)(ct,{theme:e,shapes:s,particles:c,hideShapes:i,disableVignette:a}):(0,P.jsx)(lt,{theme:e,audioPower:t,audioBands:n,shapes:s,particles:c,hideShapes:i,disableVignette:a})})},dt=N.memo(e=>{let t=String(e.seed??`default`);return(0,P.jsx)(`div`,{className:`absolute inset-0 overflow-hidden pointer-events-none`,children:(0,P.jsx)(te,{mode:`sync`,children:(0,P.jsx)(ut,{...e},t)})})},(e,t)=>{if(e.seed!==t.seed||e.audioPower!==t.audioPower||e.hideShapes!==t.hideShapes||e.disableVignette!==t.disableVignette||e.paused!==t.paused)return!1;let n=e.audioBands,r=t.audioBands;if(!n!=!r)return!1;let i=!0;if(n&&r&&(i=n.bass===r.bass&&n.lowMid===r.lowMid&&n.mid===r.mid&&n.vocal===r.vocal&&n.treble===r.treble),!i)return!1;let a=e.theme,o=t.theme,s=a.backgroundColor===o.backgroundColor&&a.primaryColor===o.primaryColor&&a.secondaryColor===o.secondaryColor&&a.accentColor===o.accentColor,c=!!(a.lyricsIcons===o.lyricsIcons||a.lyricsIcons?.length===o.lyricsIcons?.length&&a.lyricsIcons?.every((e,t)=>e===o.lyricsIcons?.[t]));return s&&c}),ft=i({default:()=>pt}),pt=qe({mode:`common`,order:10,labelKey:`options.visualizerBackgroundModeCommon`,labelFallback:`Common`,render:({config:e,theme:t,coverUrl:n,audioPower:r,audioBands:i,seed:a,staticMode:o,paused:s})=>{let c=e?.common,l=c?.useCoverColorBg??!1;return(0,P.jsxs)(P.Fragment,{children:[l&&(0,P.jsx)(we.div,{initial:{opacity:0},animate:{opacity:1},exit:{opacity:0},transition:{duration:1},className:`absolute inset-0 z-0`,children:(0,P.jsx)(nt,{coverUrl:n,theme:t})},`fluid-bg`),(0,P.jsx)(`div`,{className:`absolute inset-0 z-0 transition-all duration-1000`,style:{backgroundColor:t.backgroundColor,opacity:l?c?.opacity??.75:1}}),!o&&(0,P.jsx)(`div`,{className:`absolute inset-0 z-0`,children:(0,P.jsx)(dt,{theme:t,audioPower:r,audioBands:i,seed:a,hideShapes:c?.disableGeometricBackground??!1,disableVignette:c?.disableVignette??!1,paused:s})})]})},renderSettingsPanel:e=>(0,P.jsx)(Xe,{...e}),renderQuickControls:({config:e,actions:t,t:n,theme:r})=>{let i=e?.common?.useCoverColorBg??!1;return(0,P.jsx)(Ye,{active:i,theme:r,label:n(i?`theme.addCoverColor`:`theme.useDefaultColor`),onToggle:()=>t?.common?.onCoverColorChange?.(!i),children:(0,P.jsx)(s,{size:14})})},resetSettings:e=>{e?.common?.onOpacityChange?.(.75),e?.common?.onCoverColorChange?.(!1),e?.common?.onDisableVignetteChange?.(!1),e?.common?.onDisableGeometricChange?.(!1)}}),mt={maxColorCount:10},ht=`#version 300 es
precision mediump float;

uniform float u_time;

uniform vec4 u_colors[${mt.maxColorCount}];
uniform float u_colorsCount;

uniform float u_distortion;
uniform float u_swirl;
uniform float u_grainMixer;
uniform float u_grainOverlay;

in vec2 v_objectUV;
out vec4 fragColor;

${D}
${he}
${Se}

float valueNoise(vec2 st) {
  vec2 i = floor(st);
  vec2 f = fract(st);
  float a = hash21(i);
  float b = hash21(i + vec2(1.0, 0.0));
  float c = hash21(i + vec2(0.0, 1.0));
  float d = hash21(i + vec2(1.0, 1.0));
  vec2 u = f * f * (3.0 - 2.0 * f);
  float x1 = mix(a, b, u.x);
  float x2 = mix(c, d, u.x);
  return mix(x1, x2, u.y);
}

float noise(vec2 n, vec2 seedOffset) {
  return valueNoise(n + seedOffset);
}

vec2 getPosition(int i, float t) {
  float a = float(i) * .37;
  float b = .6 + fract(float(i) / 3.) * .9;
  float c = .8 + fract(float(i + 1) / 4.);

  float x = sin(t * b + a);
  float y = cos(t * c + a * 1.5);

  return .5 + .5 * vec2(x, y);
}

void main() {
  vec2 uv = v_objectUV;
  uv += .5;
  vec2 grainUV = uv * 1000.;

  float grain = noise(grainUV, vec2(0.));
  float mixerGrain = .4 * u_grainMixer * (grain - .5);

  const float firstFrameOffset = 41.5;
  float t = .5 * (u_time + firstFrameOffset);

  float radius = smoothstep(0., 1., length(uv - .5));
  float center = 1. - radius;
  for (float i = 1.; i <= 2.; i++) {
    uv.x += u_distortion * center / i * sin(t + i * .4 * smoothstep(.0, 1., uv.y)) * cos(.2 * t + i * 2.4 * smoothstep(.0, 1., uv.y));
    uv.y += u_distortion * center / i * cos(t + i * 2. * smoothstep(.0, 1., uv.x));
  }

  vec2 uvRotated = uv;
  uvRotated -= vec2(.5);
  float angle = 3. * u_swirl * radius;
  uvRotated = rotate(uvRotated, -angle);
  uvRotated += vec2(.5);

  vec3 color = vec3(0.);
  float opacity = 0.;
  float totalWeight = 0.;

  for (int i = 0; i < ${mt.maxColorCount}; i++) {
    if (i >= int(u_colorsCount)) break;

    vec2 pos = getPosition(i, t) + mixerGrain;
    vec3 colorFraction = u_colors[i].rgb * u_colors[i].a;
    float opacityFraction = u_colors[i].a;

    float dist = length(uvRotated - pos);

    dist = pow(dist, 3.5);
    float weight = 1. / (dist + 1e-3);
    color += colorFraction * weight;
    opacity += opacityFraction * weight;
    totalWeight += weight;
  }

  color /= max(1e-4, totalWeight);
  opacity /= max(1e-4, totalWeight);

  float grainOverlay = valueNoise(rotate(grainUV, 1.) + vec2(3.));
  grainOverlay = mix(grainOverlay, valueNoise(rotate(grainUV, 2.) + vec2(-1.)), .5);
  grainOverlay = pow(grainOverlay, 1.3);

  float grainOverlayV = grainOverlay * 2. - 1.;
  vec3 grainOverlayColor = vec3(step(0., grainOverlayV));
  float grainOverlayStrength = u_grainOverlay * abs(grainOverlayV);
  grainOverlayStrength = pow(grainOverlayStrength, .8);
  color = mix(color, grainOverlayColor, .35 * grainOverlayStrength);

  opacity += .5 * grainOverlayStrength;
  opacity = clamp(opacity, 0., 1.);

  fragColor = vec4(color, opacity);
}
`,gt=`#version 300 es
precision mediump float;

uniform float u_time;

uniform vec2 u_resolution;
uniform float u_pixelRatio;
uniform float u_originX;
uniform float u_originY;
uniform float u_worldWidth;
uniform float u_worldHeight;
uniform float u_fit;
uniform float u_scale;
uniform float u_rotation;
uniform float u_offsetX;
uniform float u_offsetY;

uniform float u_pxSize;
uniform vec4 u_colorBack;
uniform vec4 u_colorFront;
uniform float u_shape;
uniform float u_type;

out vec4 fragColor;

${xe}
${D}
${le}
${Se}

float getSimplexNoise(vec2 uv, float t) {
  float noise = .5 * snoise(uv - vec2(0., .3 * t));
  noise += .5 * snoise(2. * uv + vec2(0., .32 * t));

  return noise;
}

const int bayer2x2[4] = int[4](0, 2, 3, 1);
const int bayer4x4[16] = int[16](
0, 8, 2, 10,
12, 4, 14, 6,
3, 11, 1, 9,
15, 7, 13, 5
);

const int bayer8x8[64] = int[64](
0, 32, 8, 40, 2, 34, 10, 42,
48, 16, 56, 24, 50, 18, 58, 26,
12, 44, 4, 36, 14, 46, 6, 38,
60, 28, 52, 20, 62, 30, 54, 22,
3, 35, 11, 43, 1, 33, 9, 41,
51, 19, 59, 27, 49, 17, 57, 25,
15, 47, 7, 39, 13, 45, 5, 37,
63, 31, 55, 23, 61, 29, 53, 21
);

float getBayerValue(vec2 uv, int size) {
  ivec2 pos = ivec2(fract(uv / float(size)) * float(size));
  int index = pos.y * size + pos.x;

  if (size == 2) {
    return float(bayer2x2[index]) / 4.0;
  } else if (size == 4) {
    return float(bayer4x4[index]) / 16.0;
  } else if (size == 8) {
    return float(bayer8x8[index]) / 64.0;
  }
  return 0.0;
}


void main() {
  float t = .5 * u_time;

  float pxSize = u_pxSize * u_pixelRatio;
  vec2 pxSizeUV = gl_FragCoord.xy - .5 * u_resolution;
  pxSizeUV /= pxSize;
  vec2 canvasPixelizedUV = (floor(pxSizeUV) + .5) * pxSize;
  vec2 normalizedUV = canvasPixelizedUV / u_resolution;

  vec2 ditheringNoiseUV = canvasPixelizedUV;
  vec2 shapeUV = normalizedUV;

  vec2 boxOrigin = vec2(.5 - u_originX, u_originY - .5);
  vec2 givenBoxSize = vec2(u_worldWidth, u_worldHeight);
  givenBoxSize = max(givenBoxSize, vec2(1.)) * u_pixelRatio;
  float r = u_rotation * PI / 180.;
  mat2 graphicRotation = mat2(cos(r), sin(r), -sin(r), cos(r));
  vec2 graphicOffset = vec2(-u_offsetX, u_offsetY);

  float patternBoxRatio = givenBoxSize.x / givenBoxSize.y;
  vec2 boxSize = vec2(
  (u_worldWidth == 0.) ? u_resolution.x : givenBoxSize.x,
  (u_worldHeight == 0.) ? u_resolution.y : givenBoxSize.y
  );
  
  if (u_shape > 3.5) {
    vec2 objectBoxSize = vec2(0.);
    // fit = none
    objectBoxSize.x = min(boxSize.x, boxSize.y);
    if (u_fit == 1.) { // fit = contain
      objectBoxSize.x = min(u_resolution.x, u_resolution.y);
    } else if (u_fit == 2.) { // fit = cover
      objectBoxSize.x = max(u_resolution.x, u_resolution.y);
    }
    objectBoxSize.y = objectBoxSize.x;
    vec2 objectWorldScale = u_resolution.xy / objectBoxSize;

    shapeUV *= objectWorldScale;
    shapeUV += boxOrigin * (objectWorldScale - 1.);
    shapeUV += vec2(-u_offsetX, u_offsetY);
    shapeUV /= u_scale;
    shapeUV = graphicRotation * shapeUV;
  } else {
    vec2 patternBoxSize = vec2(0.);
    // fit = none
    patternBoxSize.x = patternBoxRatio * min(boxSize.x / patternBoxRatio, boxSize.y);
    float patternWorldNoFitBoxWidth = patternBoxSize.x;
    if (u_fit == 1.) { // fit = contain
      patternBoxSize.x = patternBoxRatio * min(u_resolution.x / patternBoxRatio, u_resolution.y);
    } else if (u_fit == 2.) { // fit = cover
      patternBoxSize.x = patternBoxRatio * max(u_resolution.x / patternBoxRatio, u_resolution.y);
    }
    patternBoxSize.y = patternBoxSize.x / patternBoxRatio;
    vec2 patternWorldScale = u_resolution.xy / patternBoxSize;

    shapeUV += vec2(-u_offsetX, u_offsetY) / patternWorldScale;
    shapeUV += boxOrigin;
    shapeUV -= boxOrigin / patternWorldScale;
    shapeUV *= u_resolution.xy;
    shapeUV /= u_pixelRatio;
    if (u_fit > 0.) {
      shapeUV *= (patternWorldNoFitBoxWidth / patternBoxSize.x);
    }
    shapeUV /= u_scale;
    shapeUV = graphicRotation * shapeUV;
    shapeUV += boxOrigin / patternWorldScale;
    shapeUV -= boxOrigin;
    shapeUV += .5;
  }

  float shape = 0.;
  if (u_shape < 1.5) {
    // Simplex noise
    shapeUV *= .001;

    shape = 0.5 + 0.5 * getSimplexNoise(shapeUV, t);
    shape = smoothstep(0.3, 0.9, shape);

  } else if (u_shape < 2.5) {
    // Warp
    shapeUV *= .003;

    for (float i = 1.0; i < 6.0; i++) {
      shapeUV.x += 0.6 / i * cos(i * 2.5 * shapeUV.y + t);
      shapeUV.y += 0.6 / i * cos(i * 1.5 * shapeUV.x + t);
    }

    shape = .15 / max(0.001, abs(sin(t - shapeUV.y - shapeUV.x)));
    shape = smoothstep(0.02, 1., shape);

  } else if (u_shape < 3.5) {
    // Dots
    shapeUV *= .05;

    float stripeIdx = floor(2. * shapeUV.x / TWO_PI);
    float rand = hash11(stripeIdx * 10.);
    rand = sign(rand - .5) * pow(.1 + abs(rand), .4);
    shape = sin(shapeUV.x) * cos(shapeUV.y - 5. * rand * t);
    shape = pow(abs(shape), 6.);

  } else if (u_shape < 4.5) {
    // Sine wave
    shapeUV *= 4.;

    float wave = cos(.5 * shapeUV.x - 2. * t) * sin(1.5 * shapeUV.x + t) * (.75 + .25 * cos(3. * t));
    shape = 1. - smoothstep(-1., 1., shapeUV.y + wave);

  } else if (u_shape < 5.5) {
    // Ripple

    float dist = length(shapeUV);
    float waves = sin(pow(dist, 1.7) * 7. - 3. * t) * .5 + .5;
    shape = waves;

  } else if (u_shape < 6.5) {
    // Swirl

    float l = length(shapeUV);
    float angle = 6. * atan(shapeUV.y, shapeUV.x) + 4. * t;
    float twist = 1.2;
    float offset = 1. / pow(max(l, 1e-6), twist) + angle / TWO_PI;
    float mid = smoothstep(0., 1., pow(l, twist));
    shape = mix(0., fract(offset), mid);

  } else {
    // Sphere
    shapeUV *= 2.;

    float d = 1. - pow(length(shapeUV), 2.);
    vec3 pos = vec3(shapeUV, sqrt(max(0., d)));
    vec3 lightPos = normalize(vec3(cos(1.5 * t), .8, sin(1.25 * t)));
    shape = .5 + .5 * dot(lightPos, pos);
    shape *= step(0., d);
  }


  int type = int(floor(u_type));
  float dithering = 0.0;

  switch (type) {
    case 1: {
      dithering = step(hash21(ditheringNoiseUV), shape);
    } break;
    case 2:
    dithering = getBayerValue(pxSizeUV, 2);
    break;
    case 3:
    dithering = getBayerValue(pxSizeUV, 4);
    break;
    default :
    dithering = getBayerValue(pxSizeUV, 8);
    break;
  }

  dithering -= .5;
  float res = step(.5, shape + dithering);

  vec3 fgColor = u_colorFront.rgb * u_colorFront.a;
  float fgOpacity = u_colorFront.a;
  vec3 bgColor = u_colorBack.rgb * u_colorBack.a;
  float bgOpacity = u_colorBack.a;

  vec3 color = fgColor * res;
  float opacity = fgOpacity * res;

  color += bgColor * (1. - opacity);
  opacity += bgOpacity * (1. - opacity);

  fragColor = vec4(color, opacity);
}
`,_t={simplex:1,warp:2,dots:3,wave:4,ripple:5,swirl:6,sphere:7},vt={random:1,"2x2":2,"4x4":3,"8x8":4},yt=`#version 300 es
precision mediump float;

uniform vec2 u_resolution;
uniform float u_pixelRatio;

uniform vec4 u_colorFront;
uniform vec4 u_colorBack;

uniform sampler2D u_image;
uniform float u_imageAspectRatio;

uniform float u_contrast;
uniform float u_roughness;
uniform float u_fiber;
uniform float u_fiberSize;
uniform float u_crumples;
uniform float u_crumpleSize;
uniform float u_folds;
uniform float u_foldCount;
uniform float u_drops;
uniform float u_seed;
uniform float u_fade;

uniform sampler2D u_noiseTexture;

in vec2 v_imageUV;

out vec4 fragColor;

float getUvFrame(vec2 uv) {
  float aax = 2. * fwidth(uv.x);
  float aay = 2. * fwidth(uv.y);

  float left   = smoothstep(0., aax, uv.x);
  float right = 1. - smoothstep(1. - aax, 1., uv.x);
  float bottom = smoothstep(0., aay, uv.y);
  float top = 1. - smoothstep(1. - aay, 1., uv.y);

  return left * right * bottom * top;
}

${D}
${he}
${se}
float valueNoise(vec2 st) {
  vec2 i = floor(st);
  vec2 f = fract(st);
  float a = randomR(i);
  float b = randomR(i + vec2(1.0, 0.0));
  float c = randomR(i + vec2(0.0, 1.0));
  float d = randomR(i + vec2(1.0, 1.0));
  vec2 u = f * f * (3.0 - 2.0 * f);
  float x1 = mix(a, b, u.x);
  float x2 = mix(c, d, u.x);
  return mix(x1, x2, u.y);
}
float fbm(vec2 n) {
  float total = 0.0, amplitude = .4;
  for (int i = 0; i < 3; i++) {
    total += valueNoise(n) * amplitude;
    n *= 1.99;
    amplitude *= 0.65;
  }
  return total;
}


float randomG(vec2 p) {
  vec2 uv = floor(p) / 50. + .5;
  return texture(u_noiseTexture, fract(uv)).g;
}
float roughness(vec2 p) {
  p *= .1;
  float o = 0.;
  for (float i = 0.; ++i < 4.; p *= 2.1) {
    vec4 w = vec4(floor(p), ceil(p));
    vec2 f = fract(p);
    o += mix(
    mix(randomG(w.xy), randomG(w.xw), f.y),
    mix(randomG(w.zy), randomG(w.zw), f.y),
    f.x);
    o += .2 / exp(2. * abs(sin(.2 * p.x + .5 * p.y)));
  }
  return o / 3.;
}

${v}

vec2 randomGB(vec2 p) {
  vec2 uv = floor(p) / 50. + .5;
  return texture(u_noiseTexture, fract(uv)).gb;
}
float crumpledNoise(vec2 t, float pw) {
  vec2 p = floor(t);
  float wsum = 0.;
  float cl = 0.;
  for (int y = -1; y < 2; y += 1) {
    for (int x = -1; x < 2; x += 1) {
      vec2 b = vec2(float(x), float(y));
      vec2 q = b + p;
      vec2 q2 = q - floor(q / 8.) * 8.;
      vec2 c = q + randomGB(q2);
      vec2 r = c - t;
      float w = pow(smoothstep(0., 1., 1. - abs(r.x)), pw) * pow(smoothstep(0., 1., 1. - abs(r.y)), pw);
      cl += (.5 + .5 * sin((q2.x + q2.y * 5.) * 8.)) * w;
      wsum += w;
    }
  }
  return pow(wsum != 0.0 ? cl / wsum : 0.0, .5) * 2.;
}
float crumplesShape(vec2 uv) {
  return crumpledNoise(uv * .25, 16.) * crumpledNoise(uv * .5, 2.);
}


vec2 folds(vec2 uv) {
  vec3 pp = vec3(0.);
  float l = 9.;
  for (float i = 0.; i < 15.; i++) {
    if (i >= u_foldCount) break;
    vec2 rand = randomGB(vec2(i, i * u_seed));
    float an = rand.x * TWO_PI;
    vec2 p = vec2(cos(an), sin(an)) * rand.y;
    float dist = distance(uv, p);
    l = min(l, dist);

    if (l == dist) {
      pp.xy = (uv - p.xy);
      pp.z = dist;
    }
  }
  return mix(pp.xy, vec2(0.), pow(pp.z, .25));
}

float drops(vec2 uv) {
  vec2 iDropsUV = floor(uv);
  vec2 fDropsUV = fract(uv);
  float dropsMinDist = 1.;
  for (int j = -1; j <= 1; j++) {
    for (int i = -1; i <= 1; i++) {
      vec2 neighbor = vec2(float(i), float(j));
      vec2 offset = randomGB(iDropsUV + neighbor);
      offset = .5 + .5 * sin(10. * u_seed + TWO_PI * offset);
      vec2 pos = neighbor + offset - fDropsUV;
      float dist = length(pos);
      dropsMinDist = min(dropsMinDist, dropsMinDist*dist);
    }
  }
  return 1. - smoothstep(.05, .09, pow(dropsMinDist, .5));
}

float lst(float edge0, float edge1, float x) {
  return clamp((x - edge0) / (edge1 - edge0), 0.0, 1.0);
}

void main() {

  vec2 imageUV = v_imageUV;
  vec2 patternUV = v_imageUV - .5;
  patternUV = 5. * (patternUV * vec2(u_imageAspectRatio, 1.));

  vec2 roughnessUv = 1.5 * (gl_FragCoord.xy - .5 * u_resolution) / u_pixelRatio;
  float roughness = roughness(roughnessUv + vec2(1., 0.)) - roughness(roughnessUv - vec2(1., 0.));

  vec2 crumplesUV = fract(patternUV * .02 / u_crumpleSize - u_seed) * 32.;
  float crumples = u_crumples * (crumplesShape(crumplesUV + vec2(.05, 0.)) - crumplesShape(crumplesUV));

  vec2 fiberUV = 2. / u_fiberSize * patternUV;
  float fiber = fiberNoise(fiberUV, vec2(0.));
  fiber = .5 * u_fiber * (fiber - 1.);

  vec2 normal = vec2(0.);
  vec2 normalImage = vec2(0.);

  vec2 foldsUV = patternUV * .12;
  foldsUV = rotate(foldsUV, 4. * u_seed);
  vec2 w = folds(foldsUV);
  foldsUV = rotate(foldsUV + .007 * cos(u_seed), .01 * sin(u_seed));
  vec2 w2 = folds(foldsUV);

  float drops = u_drops * drops(patternUV * 2.);

  float fade = u_fade * fbm(.17 * patternUV + 10. * u_seed);
  fade = clamp(8. * fade * fade * fade, 0., 1.);

  w = mix(w, vec2(0.), fade);
  w2 = mix(w2, vec2(0.), fade);
  crumples = mix(crumples, 0., fade);
  drops = mix(drops, 0., fade);
  fiber *= mix(1., .5, fade);
  roughness *= mix(1., .5, fade);

  normal.xy += u_folds * min(5. * u_contrast, 1.) * 4. * max(vec2(0.), w + w2);
  normalImage.xy += u_folds * 2. * w;

  normal.xy += crumples;
  normalImage.xy += 1.5 * crumples;

  normal.xy += 3. * drops;
  normalImage.xy += .2 * drops;

  normal.xy += u_roughness * 1.5 * roughness;
  normal.xy += fiber;

  normalImage += u_roughness * .75 * roughness;
  normalImage += .2 * fiber;

  vec3 lightPos = vec3(1., 2., 1.);
  float res = dot(normalize(vec3(normal, 9.5 - 9. * pow(u_contrast, .1))), normalize(lightPos));

  vec3 fgColor = u_colorFront.rgb * u_colorFront.a;
  float fgOpacity = u_colorFront.a;
  vec3 bgColor = u_colorBack.rgb * u_colorBack.a;
  float bgOpacity = u_colorBack.a;

  imageUV += .02 * normalImage;
  float frame = getUvFrame(imageUV);
  vec4 image = texture(u_image, imageUV);
  image.rgb += .6 * pow(u_contrast, .4) * (res - .7);

  frame *= image.a;

  vec3 color = fgColor * res;
  float opacity = fgOpacity * res;

  color += bgColor * (1. - opacity);
  opacity += bgOpacity * (1. - opacity);
  opacity = mix(opacity, 1., frame);

  color -= .007 * drops;

  color.rgb = mix(color, image.rgb, frame);

  fragColor = vec4(color, opacity);
}
`,bt=`#version 300 es
precision mediump float;

uniform vec2 u_resolution;
uniform float u_pixelRatio;
uniform float u_rotation;

uniform vec4 u_colorBack;
uniform vec4 u_colorShadow;
uniform vec4 u_colorHighlight;

uniform sampler2D u_image;
uniform float u_imageAspectRatio;

uniform float u_size;
uniform float u_shadows;
uniform float u_angle;
uniform float u_stretch;
uniform float u_shape;
uniform float u_distortion;
uniform float u_highlights;
uniform float u_distortionShape;
uniform float u_shift;
uniform float u_blur;
uniform float u_edges;
uniform float u_marginLeft;
uniform float u_marginRight;
uniform float u_marginTop;
uniform float u_marginBottom;
uniform float u_grainMixer;
uniform float u_grainOverlay;

in vec2 v_imageUV;

out vec4 fragColor;

${D}
${he}
${Se}

float valueNoise(vec2 st) {
  vec2 i = floor(st);
  vec2 f = fract(st);
  float a = hash21(i);
  float b = hash21(i + vec2(1.0, 0.0));
  float c = hash21(i + vec2(0.0, 1.0));
  float d = hash21(i + vec2(1.0, 1.0));
  vec2 u = f * f * (3.0 - 2.0 * f);
  float x1 = mix(a, b, u.x);
  float x2 = mix(c, d, u.x);
  return mix(x1, x2, u.y);
}

float getUvFrame(vec2 uv, float softness) {
  float aax = 2. * fwidth(uv.x);
  float aay = 2. * fwidth(uv.y);
  float left   = smoothstep(0., aax + softness, uv.x);
  float right  = 1. - smoothstep(1. - softness - aax, 1., uv.x);
  float bottom = smoothstep(0., aay + softness, uv.y);
  float top    = 1. - smoothstep(1. - softness - aay, 1., uv.y);
  return left * right * bottom * top;
}

const int MAX_RADIUS = 50;
vec4 samplePremultiplied(sampler2D tex, vec2 uv) {
  vec4 c = texture(tex, uv);
  c.rgb *= c.a;
  return c;
}
vec4 getBlur(sampler2D tex, vec2 uv, vec2 texelSize, vec2 dir, float sigma) {
  if (sigma <= .5) return texture(tex, uv);
  int radius = int(min(float(MAX_RADIUS), ceil(3.0 * sigma)));

  float twoSigma2 = 2.0 * sigma * sigma;
  float gaussianNorm = 1.0 / sqrt(TWO_PI * sigma * sigma);

  vec4 sum = samplePremultiplied(tex, uv) * gaussianNorm;
  float weightSum = gaussianNorm;

  for (int i = 1; i <= MAX_RADIUS; i++) {
    if (i > radius) break;

    float x = float(i);
    float w = exp(-(x * x) / twoSigma2) * gaussianNorm;

    vec2 offset = dir * texelSize * x;
    vec4 s1 = samplePremultiplied(tex, uv + offset);
    vec4 s2 = samplePremultiplied(tex, uv - offset);

    sum += (s1 + s2) * w;
    weightSum += 2.0 * w;
  }

  vec4 result = sum / weightSum;
  if (result.a > 0.) {
    result.rgb /= result.a;
  }

  return result;
}

vec2 rotateAspect(vec2 p, float a, float aspect) {
  p.x *= aspect;
  p = rotate(p, a);
  p.x /= aspect;
  return p;
}

float smoothFract(float x) {
  float f = fract(x);
  float w = fwidth(x);

  float edge = abs(f - 0.5) - 0.5;
  float band = smoothstep(-w, w, edge);

  return mix(f, 1.0 - f, band);
}

void main() {

  float patternRotation = -u_angle * PI / 180.;
  float patternSize = mix(200., 5., u_size);

  vec2 uv = v_imageUV;

  vec2 uvMask = gl_FragCoord.xy / u_resolution.xy;
  vec2 sw = vec2(.005);
  vec4 margins = vec4(u_marginLeft, u_marginTop, u_marginRight, u_marginBottom);
  float mask =
  smoothstep(margins[0], margins[0] + sw.x, uvMask.x + sw.x) *
  smoothstep(margins[2], margins[2] + sw.x, 1.0 - uvMask.x + sw.x) *
  smoothstep(margins[1], margins[1] + sw.y, uvMask.y + sw.y) *
  smoothstep(margins[3], margins[3] + sw.y, 1.0 - uvMask.y + sw.y);
  float maskOuter =
  smoothstep(margins[0] - sw.x, margins[0], uvMask.x + sw.x) *
  smoothstep(margins[2] - sw.x, margins[2], 1.0 - uvMask.x + sw.x) *
  smoothstep(margins[1] - sw.y, margins[1], uvMask.y + sw.y) *
  smoothstep(margins[3] - sw.y, margins[3], 1.0 - uvMask.y + sw.y);
  float maskStroke = maskOuter - mask;
  float maskInner =
  smoothstep(margins[0] - 2. * sw.x, margins[0], uvMask.x) *
  smoothstep(margins[2] - 2. * sw.x, margins[2], 1.0 - uvMask.x) *
  smoothstep(margins[1] - 2. * sw.y, margins[1], uvMask.y) *
  smoothstep(margins[3] - 2. * sw.y, margins[3], 1.0 - uvMask.y);
  float maskStrokeInner = maskInner - mask;

  uv -= .5;
  uv *= patternSize;
  uv = rotateAspect(uv, patternRotation, u_imageAspectRatio);

  float curve = 0.;
  float patternY = uv.y / u_imageAspectRatio;
  if (u_shape > 4.5) {
    // pattern
    curve = .5 + .5 * sin(.5 * PI * uv.x) * cos(.5 * PI * patternY);
  } else if (u_shape > 3.5) {
    // zigzag
    curve = 10. * abs(fract(.1 * patternY) - .5);
  } else if (u_shape > 2.5) {
    // wave
    curve = 4. * sin(.23 * patternY);
  } else if (u_shape > 1.5) {
    // lines irregular
    curve = .5 + .5 * sin(.5 * uv.x) * sin(1.7 * uv.x);
  } else {
    // lines
  }

  vec2 UvToFract = uv + curve;
  vec2 fractOrigUV = fract(uv);
  vec2 floorOrigUV = floor(uv);

  float x = smoothFract(UvToFract.x);
  float xNonSmooth = fract(UvToFract.x) + .0001;

  float highlightsWidth = 2. * max(.001, fwidth(UvToFract.x));
  highlightsWidth += 2. * maskStrokeInner;
  float highlights = smoothstep(0., highlightsWidth, xNonSmooth);
  highlights *= smoothstep(1., 1. - highlightsWidth, xNonSmooth);
  highlights = 1. - highlights;
  highlights *= u_highlights;
  highlights = clamp(highlights, 0., 1.);
  highlights *= mask;

  float shadows = pow(x, 1.3);
  float distortion = 0.;
  float fadeX = 1.;
  float frameFade = 0.;

  float aa = fwidth(xNonSmooth);
  aa = max(aa, fwidth(uv.x));
  aa = max(aa, fwidth(UvToFract.x));
  aa = max(aa, .0001);

  if (u_distortionShape == 1.) {
    distortion = -pow(1.5 * x, 3.);
    distortion += (.5 - u_shift);

    frameFade = pow(1.5 * x, 3.);
    aa = max(.2, aa);
    aa += mix(.2, 0., u_size);
    fadeX = smoothstep(0., aa, xNonSmooth) * smoothstep(1., 1. - aa, xNonSmooth);
    distortion = mix(.5, distortion, fadeX);
  } else if (u_distortionShape == 2.) {
    distortion = 2. * pow(x, 2.);
    distortion -= (.5 + u_shift);

    frameFade = pow(abs(x - .5), 4.);
    aa = max(.2, aa);
    aa += mix(.2, 0., u_size);
    fadeX = smoothstep(0., aa, xNonSmooth) * smoothstep(1., 1. - aa, xNonSmooth);
    distortion = mix(.5, distortion, fadeX);
    frameFade = mix(1., frameFade, .5 * fadeX);
  } else if (u_distortionShape == 3.) {
    distortion = pow(2. * (xNonSmooth - .5), 6.);
    distortion -= .25;
    distortion -= u_shift;

    frameFade = 1. - 2. * pow(abs(x - .4), 2.);
    aa = .15;
    aa += mix(.1, 0., u_size);
    fadeX = smoothstep(0., aa, xNonSmooth) * smoothstep(1., 1. - aa, xNonSmooth);
    frameFade = mix(1., frameFade, fadeX);

  } else if (u_distortionShape == 4.) {
    x = xNonSmooth;
    distortion = sin((x + .25) * TWO_PI);
    shadows = .5 + .5 * asin(distortion) / (.5 * PI);
    distortion *= .5;
    distortion -= u_shift;
    frameFade = .5 + .5 * sin(x * TWO_PI);
  } else if (u_distortionShape == 5.) {
    distortion -= pow(abs(x), .2) * x;
    distortion += .33;
    distortion -= 3. * u_shift;
    distortion *= .33;

    frameFade = .3 * (smoothstep(.0, 1., x));
    shadows = pow(x, 2.5);

    aa = max(.1, aa);
    aa += mix(.1, 0., u_size);
    fadeX = smoothstep(0., aa, xNonSmooth) * smoothstep(1., 1. - aa, xNonSmooth);
    distortion *= fadeX;
  }

  vec2 dudx = dFdx(v_imageUV);
  vec2 dudy = dFdy(v_imageUV);
  vec2 grainUV = v_imageUV - .5;
  grainUV *= (.8 / vec2(length(dudx), length(dudy)));
  grainUV += .5;
  float grain = valueNoise(grainUV);
  grain = smoothstep(.4, .7, grain);
  grain *= u_grainMixer;
  distortion = mix(distortion, 0., grain);

  shadows = min(shadows, 1.);
  shadows += maskStrokeInner;
  shadows *= mask;
  shadows = min(shadows, 1.);
  shadows *= pow(u_shadows, 2.);
  shadows = clamp(shadows, 0., 1.);

  distortion *= 3. * u_distortion;
  frameFade *= u_distortion;

  fractOrigUV.x += distortion;
  floorOrigUV = rotateAspect(floorOrigUV, -patternRotation, u_imageAspectRatio);
  fractOrigUV = rotateAspect(fractOrigUV, -patternRotation, u_imageAspectRatio);

  uv = (floorOrigUV + fractOrigUV) / patternSize;
  uv += pow(maskStroke, 4.);

  uv += vec2(.5);

  uv = mix(v_imageUV, uv, smoothstep(0., .7, mask));
  float blur = mix(0., 50., u_blur);
  blur = mix(0., blur, smoothstep(.5, 1., mask));

  float edgeDistortion = mix(.0, .04, u_edges);
  edgeDistortion += .06 * frameFade * u_edges;
  edgeDistortion *= mask;
  float frame = getUvFrame(uv, edgeDistortion);

  float stretch = 1. - smoothstep(0., .5, xNonSmooth) * smoothstep(1., 1. - .5, xNonSmooth);
  stretch = pow(stretch, 2.);
  stretch *= mask;
  stretch *= getUvFrame(uv, .1 + .05 * mask * frameFade);
  uv.y = mix(uv.y, .5, u_stretch * stretch);

  vec4 image = getBlur(u_image, uv, 1. / u_resolution / u_pixelRatio, vec2(0., 1.), blur);
  image.rgb *= image.a;
  vec4 backColor = u_colorBack;
  backColor.rgb *= backColor.a;
  vec4 highlightColor = u_colorHighlight;
  highlightColor.rgb *= highlightColor.a;
  vec4 shadowColor = u_colorShadow;

  vec3 color = highlightColor.rgb * highlights;
  float opacity = highlightColor.a * highlights;

  shadows = mix(shadows * shadowColor.a, 0., highlights);
  color = mix(color, shadowColor.rgb * shadowColor.a, .5 * shadows);
  color += .5 * pow(shadows, .5) * shadowColor.rgb;
  opacity += shadows;
  color = clamp(color, vec3(0.), vec3(1.));
  opacity = clamp(opacity, 0., 1.);

  color += image.rgb * (1. - opacity) * frame;
  opacity += image.a * (1. - opacity) * frame;

  color += backColor.rgb * (1. - opacity);
  opacity += backColor.a * (1. - opacity);

  float grainOverlay = valueNoise(rotate(grainUV, 1.) + vec2(3.));
  grainOverlay = mix(grainOverlay, valueNoise(rotate(grainUV, 2.) + vec2(-1.)), .5);
  grainOverlay = pow(grainOverlay, 1.3);

  float grainOverlayV = grainOverlay * 2. - 1.;
  vec3 grainOverlayColor = vec3(step(0., grainOverlayV));
  float grainOverlayStrength = u_grainOverlay * abs(grainOverlayV);
  grainOverlayStrength = pow(grainOverlayStrength, .8);
  grainOverlayStrength *= mask;
  color = mix(color, grainOverlayColor, .35 * grainOverlayStrength);

  opacity += .5 * grainOverlayStrength;
  opacity = clamp(opacity, 0., 1.);

  fragColor = vec4(color, opacity);
}
`,xt={lines:1,linesIrregular:2,wave:3,zigzag:4,pattern:5},St={prism:1,lens:2,contour:3,cascade:4,flat:5},Ct=`#version 300 es
precision mediump float;

uniform vec2 u_resolution;
uniform float u_pixelRatio;
uniform float u_originX;
uniform float u_originY;
uniform float u_worldWidth;
uniform float u_worldHeight;
uniform float u_fit;

uniform float u_scale;
uniform float u_rotation;
uniform float u_offsetX;
uniform float u_offsetY;

uniform vec4 u_colorFront;
uniform vec4 u_colorBack;
uniform vec4 u_colorHighlight;

uniform sampler2D u_image;
uniform float u_imageAspectRatio;

uniform float u_type;
uniform float u_pxSize;
uniform bool u_originalColors;
uniform bool u_inverted;
uniform float u_colorSteps;

out vec4 fragColor;


${Se}
${D}

float getUvFrame(vec2 uv, vec2 pad) {
  float aa = 0.0001;

  float left   = smoothstep(-pad.x, -pad.x + aa, uv.x);
  float right  = smoothstep(1.0 + pad.x, 1.0 + pad.x - aa, uv.x);
  float bottom = smoothstep(-pad.y, -pad.y + aa, uv.y);
  float top    = smoothstep(1.0 + pad.y, 1.0 + pad.y - aa, uv.y);

  return left * right * bottom * top;
}

vec2 getImageUV(vec2 uv) {
  vec2 boxOrigin = vec2(.5 - u_originX, u_originY - .5);
  float r = u_rotation * PI / 180.;
  mat2 graphicRotation = mat2(cos(r), sin(r), -sin(r), cos(r));
  vec2 graphicOffset = vec2(-u_offsetX, u_offsetY);

  vec2 imageBoxSize;
  if (u_fit == 1.) { // contain
    imageBoxSize.x = min(u_resolution.x / u_imageAspectRatio, u_resolution.y) * u_imageAspectRatio;
  } else if (u_fit == 2.) { // cover
    imageBoxSize.x = max(u_resolution.x / u_imageAspectRatio, u_resolution.y) * u_imageAspectRatio;
  } else {
    imageBoxSize.x = min(10.0, 10.0 / u_imageAspectRatio * u_imageAspectRatio);
  }
  imageBoxSize.y = imageBoxSize.x / u_imageAspectRatio;
  vec2 imageBoxScale = u_resolution.xy / imageBoxSize;

  vec2 imageUV = uv;
  imageUV *= imageBoxScale;
  imageUV += boxOrigin * (imageBoxScale - 1.);
  imageUV += graphicOffset;
  imageUV /= u_scale;
  imageUV.x *= u_imageAspectRatio;
  imageUV = graphicRotation * imageUV;
  imageUV.x /= u_imageAspectRatio;

  imageUV += .5;
  imageUV.y = 1. - imageUV.y;

  return imageUV;
}

const int bayer2x2[4] = int[4](0, 2, 3, 1);
const int bayer4x4[16] = int[16](
0, 8, 2, 10,
12, 4, 14, 6,
3, 11, 1, 9,
15, 7, 13, 5
);

const int bayer8x8[64] = int[64](
0, 32, 8, 40, 2, 34, 10, 42,
48, 16, 56, 24, 50, 18, 58, 26,
12, 44, 4, 36, 14, 46, 6, 38,
60, 28, 52, 20, 62, 30, 54, 22,
3, 35, 11, 43, 1, 33, 9, 41,
51, 19, 59, 27, 49, 17, 57, 25,
15, 47, 7, 39, 13, 45, 5, 37,
63, 31, 55, 23, 61, 29, 53, 21
);

float getBayerValue(vec2 uv, int size) {
  ivec2 pos = ivec2(fract(uv / float(size)) * float(size));
  int index = pos.y * size + pos.x;

  if (size == 2) {
    return float(bayer2x2[index]) / 4.0;
  } else if (size == 4) {
    return float(bayer4x4[index]) / 16.0;
  } else if (size == 8) {
    return float(bayer8x8[index]) / 64.0;
  }
  return 0.0;
}


void main() {

  float pxSize = u_pxSize * u_pixelRatio;
  vec2 pxSizeUV = gl_FragCoord.xy - .5 * u_resolution;
  pxSizeUV /= pxSize;
  vec2 canvasPixelizedUV = (floor(pxSizeUV) + .5) * pxSize;
  vec2 normalizedUV = canvasPixelizedUV / u_resolution;

  vec2 imageUV = getImageUV(normalizedUV);
  vec2 ditheringNoiseUV = canvasPixelizedUV;
  vec4 image = texture(u_image, imageUV);
  float frame = getUvFrame(imageUV, pxSize / u_resolution);

  int type = int(floor(u_type));
  float dithering = 0.0;

  float lum = dot(vec3(.2126, .7152, .0722), image.rgb);
  lum = u_inverted ? (1. - lum) : lum;

  switch (type) {
    case 1: {
      dithering = step(hash21(ditheringNoiseUV), lum);
    } break;
    case 2:
    dithering = getBayerValue(pxSizeUV, 2);
    break;
    case 3:
    dithering = getBayerValue(pxSizeUV, 4);
    break;
    default :
    dithering = getBayerValue(pxSizeUV, 8);
    break;
  }

  float colorSteps = max(floor(u_colorSteps), 1.);
  vec3 color = vec3(0.0);
  float opacity = 1.;

  dithering -= .5;
  float brightness = clamp(lum + dithering / colorSteps, 0.0, 1.0);
  brightness = mix(0.0, brightness, frame);
  brightness = mix(0.0, brightness, image.a);
  float quantLum = floor(brightness * colorSteps + 0.5) / colorSteps;
  quantLum = mix(0.0, quantLum, frame);

  if (u_originalColors == true) {
    vec3 normColor = image.rgb / max(lum, 0.001);
    color = normColor * quantLum;

    float quantAlpha = floor(image.a * colorSteps + 0.5) / colorSteps;
    opacity = mix(quantLum, 1., quantAlpha);
  } else {
    vec3 fgColor = u_colorFront.rgb * u_colorFront.a;
    float fgOpacity = u_colorFront.a;
    vec3 bgColor = u_colorBack.rgb * u_colorBack.a;
    float bgOpacity = u_colorBack.a;
    vec3 hlColor = u_colorHighlight.rgb * u_colorHighlight.a;
    float hlOpacity = u_colorHighlight.a;

    fgColor = mix(fgColor, hlColor, step(1.02 - .02 * u_colorSteps, brightness));
    fgOpacity = mix(fgOpacity, hlOpacity, step(1.02 - .02 * u_colorSteps, brightness));

    color = fgColor * quantLum;
    opacity = fgOpacity * quantLum;
    color += bgColor * (1.0 - opacity);
    opacity += bgOpacity * (1.0 - opacity);
  }

  fragColor = vec4(color, opacity);
}
`,wt=`#version 300 es
precision mediump float;

uniform sampler2D u_image;
uniform float u_imageAspectRatio;
uniform float u_spread;
uniform float u_bias;
uniform float u_angle;
uniform float u_perspective;
uniform float u_count;
uniform float u_dispersion;
uniform float u_dispersionShift;
uniform float u_dispersionColor;
uniform float u_focusCenter;
uniform float u_focusEdges;
uniform float u_swirl;
uniform float u_noise;
uniform float u_noiseFrequency;
uniform float u_noiseOffset;
uniform float u_lensBulge;
uniform float u_lensCircle;
uniform float u_grainMixer;
uniform float u_grainOverlay;
uniform float u_imageX;
uniform float u_imageY;

in vec2 v_imageUV;

out vec4 fragColor;

${D}
${Se}
${he}

float valueNoise(vec2 st) {
  vec2 i = floor(st);
  vec2 f = fract(st);
  float a = hash21(i);
  float b = hash21(i + vec2(1., 0.));
  float c = hash21(i + vec2(0., 1.));
  float d = hash21(i + vec2(1., 1.));
  vec2 u = f * f * (3. - 2. * f);
  return mix(mix(a, b, u.x), mix(c, d, u.x), u.y);
}

float getUvFrame(vec2 uv) {
  vec2 invAA = 1. / clamp(fwidth(uv), 1e-5, .02);
  vec2 lo = clamp(uv * invAA + .5, 0., 1.);
  vec2 hi = clamp((1. - uv) * invAA + .5, 0., 1.);
  return lo.x * hi.x * lo.y * hi.y;
}

vec4 sampleOverWhite(vec2 uv) {
  vec4 img = texture(u_image, uv);
  float cover = img.a * getUvFrame(uv);
  vec3 colorOverWhite = mix(vec3(1.), img.rgb, cover);
  return vec4(colorOverWhite, cover);
}

vec3 hueColor(float hue) {
  vec3 rgb = clamp(abs(mod(hue * 6. + vec3(0., 4., 2.), 6.) - 3.) - 1., 0., 1.);
  rgb = rgb * rgb * (3. - 2. * rgb);
  return rgb;
}
                                            
float boxInradius() {
  return .5 * min(u_imageAspectRatio, 1.);
}

float boxOutradius() {
  return .5 * length(vec2(u_imageAspectRatio, 1.));
}

float spreadReach() {
  return .7 * pow(u_spread, 1.3 + 2.7 * u_spread);
}

float innerCircleMask(float radius, float inradius) {
  return 1. - smoothstep(.5 * inradius, 1.1 * inradius, radius);
}

float dispersionCurve(float t, float biasPow) {
  float mirroredT = u_bias < 0. ? 1. - t : t;
  float curved = pow(mirroredT, biasPow);
  return u_bias < 0. ? 1. - curved : curved;
}

vec2 getSpread(vec2 fromCenter, float radius, vec2 warpedUV, float edgeAA, float inradius, float outradius, float reach, out float outStrength) {
  float angleRad = radians(u_angle);
  vec2 uniformDir = vec2(cos(angleRad), sin(angleRad));

  float invInradius = 1. / inradius;
  vec2 radialDir = fromCenter * invInradius;
  float maxLen = (outradius + reach) * invInradius;
  float radialLen = radius * invInradius;
  if (radialLen > maxLen) radialDir *= maxLen / radialLen;
  vec2 spreadDir = mix(uniformDir, radialDir, u_perspective);

  float bandProximity = smoothstep(inradius * .8, inradius, radius);
  float lensCircleMaxing = bandProximity * u_lensCircle * u_lensCircle * u_lensCircle;
  spreadDir = mix(spreadDir, radialDir, lensCircleMaxing);

  vec2 warpedAbs = abs(warpedUV - .5);
  float inner = mix(1., smoothstep(0., mix(inradius, outradius, u_focusCenter), radius), u_focusCenter);
  float boxDist = max(warpedAbs.x, warpedAbs.y) * 2.;
  float outer = mix(1., 1. - min(boxDist, 1.), u_focusEdges);
  float strength = inner * outer;

  strength *= mix(1., mix(.15, .03, max(-u_lensBulge, 0.)), lensCircleMaxing);

  vec2 outside = max(warpedAbs - .5, 0.);
  float margin = max(reach * length(spreadDir) * (1. - u_lensCircle), edgeAA);
  strength *= 1. - smoothstep(0., margin, length(outside));

  outStrength = strength;
  vec2 axis = spreadDir * (reach * strength);

  if (u_noise > 0.) {
    float turn = (valueNoise(fromCenter * u_noiseFrequency * 18. + u_noiseOffset * 30.) - .5) * 2. * u_noise;
    float cs = cos(turn), sn = sin(turn);
    axis = mat2(cs, -sn, sn, cs) * axis;
  }

  axis.x /= u_imageAspectRatio;
  return axis;
}

vec2 lensWarp(vec2 fromCenter, float radius, float inradius, out float bulgeFade) {
  bulgeFade = 1.;
  if (u_lensBulge == 0. && u_lensCircle <= 0.) return fromCenter;
  if (radius < 1e-5) return fromCenter;
  
  float r = radius;

  if (u_lensBulge != 0.) {
    float rn = radius / inradius;
    float bulge = abs(u_lensBulge) * (u_lensBulge > 0. ? 1.4 : 1.2);
    if (u_lensBulge > 0.) bulgeFade = 1. - smoothstep(1.45, 1.53, rn * bulge);
    float map = u_lensBulge > 0.
      ? tan(min(rn * bulge, 1.53)) / tan(bulge)
      : atan(rn * tan(bulge)) / bulge;
    float bulgeScale = map / rn;
    fromCenter *= bulgeScale;
    r *= bulgeScale;
  }

  if (u_lensCircle > 0.) {
    vec2 dir = fromCenter / max(r, 1e-5);
    vec2 halfBox = vec2(u_imageAspectRatio, 1.) * .5;
    float rBox = min(halfBox.x / max(abs(dir.x), 1e-4), halfBox.y / max(abs(dir.y), 1e-4));
    float band = inradius * mix(.03, .2, .5 * (u_lensBulge + 1.));
    float innerEdge = inradius - band;
    float over = smoothstep(0., 1., (r - innerEdge) / band);
    float g = r + (rBox - inradius) * pow(over, 14.);
    fromCenter = dir * mix(r, g, u_lensCircle);
  }

  return fromCenter;
}

void main() {
  vec2 uv = v_imageUV;

  float invAspect = 1. / u_imageAspectRatio;
  float inradius = boxInradius();
  float outradius = boxOutradius();
  float reach = spreadReach();

  vec2 fromCenter = uv - .5;
  fromCenter.x *= u_imageAspectRatio;
  float radius = length(fromCenter);

  float bulgeFade;
  vec2 warpedFromCenter = lensWarp(fromCenter, radius, inradius, bulgeFade);
  vec2 baseUV = vec2(warpedFromCenter.x * invAspect, warpedFromCenter.y) + .5;

  vec2 baseDerivative = fwidth(baseUV);
  float edgeAA = clamp(2. * max(baseDerivative.x, baseDerivative.y), .001, .02);

  float spreadStrength;
  vec2 spreadAxis = getSpread(fromCenter, radius, baseUV, edgeAA, inradius, outradius, reach, spreadStrength);

  vec2 grainUV = vec2(0.);
  if (u_grainMixer > 0. || u_grainOverlay > 0.) {
    vec2 dudx = dFdx(v_imageUV);
    vec2 dudy = dFdy(v_imageUV);
    grainUV = (v_imageUV - .5) * (.8 / vec2(length(dudx), length(dudy))) + .5;
  }

  if (u_grainMixer > 0.) {
    float grainSeed = valueNoise(grainUV);
    vec2 jit = fract(grainSeed * vec2(157.31, 113.57)) * 2. - 1.;
    spreadAxis += jit * .3 * u_grainMixer * length(spreadAxis);
  }

  float count = floor(u_count);
  int countInteger = int(count);

  float invCount = 1. / count;
  float invSpan = 1. / max(count - 1., 1.);
  float hueBase = u_dispersionColor + .5;
  float biasPower = 1. + 2. * abs(u_bias);
  vec2 tapBias = .5 - vec2(u_imageX, u_imageY);

  float centerAmount = clamp(1. - u_dispersionShift, 0., 1.);
  float edgesAmount = clamp(1. + u_dispersionShift, 0., 1.);
  float dispersion = u_dispersion * mix(edgesAmount, centerAmount, innerCircleMask(radius, inradius));
  float dispersionPower = pow(dispersion, .8);

  float warpedRadius = length(warpedFromCenter);
  float swirlAngle = u_swirl * .4 * PI * spreadStrength * u_spread * min(1., inradius / max(warpedRadius, 1e-4));

  vec3 colorSum = vec3(0.);
  vec3 weightSum = vec3(0.);
  float coverSum = 0.;

  for (int i = 0; i < ${{maxSamples:50}.maxSamples}; i++) {
    if (i >= countInteger) break;

    float layer = float(i);
    float hue = hueBase + layer * invCount;

    float spread = layer * invSpan;
    if (u_bias != 0.) spread = dispersionCurve(spread, biasPower);

    // mix(axis, -axis, spread) is axis scaled by the signed position along the fan
    float fanPos = 1. - 2. * spread;
    vec2 tapUV = baseUV + spreadAxis * fanPos - .5;

    if (u_swirl != 0.) {
      tapUV.x *= u_imageAspectRatio;
      tapUV = rotate(tapUV, swirlAngle * fanPos);
      tapUV.x *= invAspect;
    }

    vec4 tap = sampleOverWhite(tapUV + tapBias);
    vec3 weight = 1. - dispersionPower * hueColor(hue);

    colorSum += tap.rgb * weight;
    weightSum += weight;
    coverSum += tap.a;
  }

  vec3 color = colorSum / max(weightSum, 1e-4);
  float coverAvg = coverSum * invCount;

  float ground = min(color.r, min(color.g, color.b));
  float alpha = max(coverAvg, 1. - ground);
  vec3 premult = max(color - (1. - alpha), 0.);
  fragColor = vec4(premult, alpha) * bulgeFade;

  if (u_grainOverlay > 0.) {
    float grain = valueNoise(rotate(grainUV, 1.) + vec2(3.));
    grain = mix(grain, valueNoise(rotate(grainUV, 2.) + vec2(-1.)), .5);
    grain = pow(grain, 1.3);
    float grainV = grain * 2. - 1.;
    float grainStrength = pow(u_grainOverlay * abs(grainV), .8) * fragColor.a;
    fragColor.rgb = mix(fragColor.rgb, vec3(step(0., grainV)) * fragColor.a, .35 * grainStrength);
  }
}
`,Tt=`#version 300 es
precision mediump float;

uniform float u_rotation;

uniform float u_time;

uniform vec4 u_colorFront;
uniform vec4 u_colorBack;
uniform float u_radius;
uniform float u_contrast;

uniform sampler2D u_image;
uniform float u_imageAspectRatio;

uniform float u_size;
uniform float u_grainMixer;
uniform float u_grainOverlay;
uniform float u_grainSize;
uniform float u_grid;
uniform bool u_originalColors;
uniform bool u_inverted;
uniform float u_type;

in vec2 v_imageUV;

out vec4 fragColor;

${D}
${he}
${Se}

float valueNoise(vec2 st) {
  vec2 i = floor(st);
  vec2 f = fract(st);
  float a = hash21(i);
  float b = hash21(i + vec2(1.0, 0.0));
  float c = hash21(i + vec2(0.0, 1.0));
  float d = hash21(i + vec2(1.0, 1.0));
  vec2 u = f * f * (3.0 - 2.0 * f);
  float x1 = mix(a, b, u.x);
  float x2 = mix(c, d, u.x);
  return mix(x1, x2, u.y);
}

float lst(float edge0, float edge1, float x) {
  return clamp((x - edge0) / (edge1 - edge0), 0.0, 1.0);
}

float sst(float edge0, float edge1, float x) {
  return smoothstep(edge0, edge1, x);
}

float getCircle(vec2 uv, float r, float baseR) {
  r = mix(.25 * baseR, 0., r);
  float d = length(uv - .5);
  float aa = fwidth(d);
  return 1. - smoothstep(r - aa, r + aa, d);
}

float getCell(vec2 uv) {
  float insideX = step(0.0, uv.x) * (1.0 - step(1.0, uv.x));
  float insideY = step(0.0, uv.y) * (1.0 - step(1.0, uv.y));
  return insideX * insideY;
}

float getCircleWithHole(vec2 uv, float r, float baseR) {
  float cell = getCell(uv);

  r = mix(.75 * baseR, 0., r);
  float rMod = mod(r, .5);

  float d = length(uv - .5);
  float aa = fwidth(d);
  float circle = 1. - smoothstep(rMod - aa, rMod + aa, d);
  if (r < .5) {
    return circle;
  } else {
    return cell - circle;
  }
}

float getGooeyBall(vec2 uv, float r, float baseR) {
  float d = length(uv - .5);
  float sizeRadius = .3;
  if (u_grid == 1.) {
    sizeRadius = .42;
  }
  sizeRadius = mix(sizeRadius * baseR, 0., r);
  d = 1. - sst(0., sizeRadius, d);

  d = pow(d, 2. + baseR);
  return d;
}

float getSoftBall(vec2 uv, float r, float baseR) {
  float d = length(uv - .5);
  float sizeRadius = clamp(baseR, 0., 1.);
  sizeRadius = mix(.5 * sizeRadius, 0., r);
  d = 1. - lst(0., sizeRadius, d);
  float powRadius = 1. - lst(0., 2., baseR);
  d = pow(d, 4. + 3. * powRadius);
  return d;
}

float getUvFrame(vec2 uv, vec2 pad) {
  float aa = 0.0001;

  float left   = smoothstep(-pad.x, -pad.x + aa, uv.x);
  float right  = smoothstep(1.0 + pad.x, 1.0 + pad.x - aa, uv.x);
  float bottom = smoothstep(-pad.y, -pad.y + aa, uv.y);
  float top    = smoothstep(1.0 + pad.y, 1.0 + pad.y - aa, uv.y);

  return left * right * bottom * top;
}

float sigmoid(float x, float k) {
  return 1.0 / (1.0 + exp(-k * (x - 0.5)));
}

float getLumAtPx(vec2 uv, float contrast) {
  vec4 tex = texture(u_image, uv);
  vec3 color = vec3(
  sigmoid(tex.r, contrast),
  sigmoid(tex.g, contrast),
  sigmoid(tex.b, contrast)
  );
  float lum = dot(vec3(0.2126, 0.7152, 0.0722), color);
  lum = mix(1., lum, tex.a);
  lum = u_inverted ? (1. - lum) : lum;
  return lum;
}

float getLumBall(vec2 p, vec2 pad, vec2 inCellOffset, float contrast, float baseR, float stepSize, out vec4 ballColor) {
  p += inCellOffset;
  vec2 uv_i = floor(p);
  vec2 uv_f = fract(p);
  vec2 samplingUV = (uv_i + .5 - inCellOffset) * pad + vec2(.5);
  float outOfFrame = getUvFrame(samplingUV, pad * stepSize);

  float lum = getLumAtPx(samplingUV, contrast);
  ballColor = texture(u_image, samplingUV);
  ballColor.rgb *= ballColor.a;
  ballColor *= outOfFrame;

  float ball = 0.;
  if (u_type == 0.) {
    // classic
    ball = getCircle(uv_f, lum, baseR);
  } else if (u_type == 1.) {
    // gooey
    ball = getGooeyBall(uv_f, lum, baseR);
  } else if (u_type == 2.) {
    // holes
    ball = getCircleWithHole(uv_f, lum, baseR);
  } else if (u_type == 3.) {
    // soft
    ball = getSoftBall(uv_f, lum, baseR);
  }

  return ball * outOfFrame;
}


void main() {

  float stepMultiplier = 1.;
  if (u_type == 0.) {
    // classic
    stepMultiplier = 2.;
  } else if (u_type == 1. || u_type == 3.) {
    // gooey & soft
    stepMultiplier = 6.;
  }

  float cellsPerSide = mix(300., 7., pow(u_size, .7));
  cellsPerSide /= stepMultiplier;
  float cellSizeY = 1. / cellsPerSide;
  vec2 pad = cellSizeY * vec2(1. / u_imageAspectRatio, 1.);
  if (u_type == 1. && u_grid == 1.) {
    // gooey diagonal grid works differently
    pad *= .7;
  }

  vec2 uv = v_imageUV;
  uv -= vec2(.5);
  uv /= pad;

  float contrast = mix(0., 15., pow(u_contrast, 1.5));
  float baseRadius = u_radius;
  if (u_originalColors == true) {
    contrast = mix(.1, 4., pow(u_contrast, 2.));
    baseRadius = 2. * pow(.5 * u_radius, .3);
  }

  float totalShape = 0.;
  vec3 totalColor = vec3(0.);
  float totalOpacity = 0.;

  vec4 ballColor;
  float shape;
  float stepSize = 1. / stepMultiplier;
  for (float x = -0.5; x < 0.5; x += stepSize) {
    for (float y = -0.5; y < 0.5; y += stepSize) {
      vec2 offset = vec2(x, y);

      if (u_grid == 1.) {
        float rowIndex = floor((y + .5) / stepSize);
        float colIndex = floor((x + .5) / stepSize);
        if (stepSize == 1.) {
          rowIndex = floor(uv.y + y + 1.);
          if (u_type == 1.) {
            colIndex = floor(uv.x + x + 1.);
          }
        }
        if (u_type == 1.) {
          if (mod(rowIndex + colIndex, 2.) == 1.) {
            continue;
          }
        } else {
          if (mod(rowIndex, 2.) == 1.) {
            offset.x += .5 * stepSize;
          }
        }
      }

      shape = getLumBall(uv, pad, offset, contrast, baseRadius, stepSize, ballColor);
      totalColor   += ballColor.rgb * shape;
      totalShape   += shape;
      totalOpacity += shape;
    }
  }

  const float eps = 1e-4;

  totalColor /= max(totalShape, eps);
  totalOpacity /= max(totalShape, eps);

  float finalShape = 0.;
  if (u_type == 0.) {
    finalShape = min(1., totalShape);
  } else if (u_type == 1.) {
    float aa = fwidth(totalShape);
    float th = .5;
    finalShape = smoothstep(th - aa, th + aa, totalShape);
  } else if (u_type == 2.) {
    finalShape = min(1., totalShape);
  } else if (u_type == 3.) {
    finalShape = totalShape;
  }

  vec2 grainSize = mix(2000., 200., u_grainSize) * vec2(1., 1. / u_imageAspectRatio);
  vec2 grainUV = v_imageUV - .5;
  grainUV *= grainSize;
  grainUV += .5;
  float grain = valueNoise(grainUV);
  grain = smoothstep(.55, .7 + .2 * u_grainMixer, grain);
  grain *= u_grainMixer;
  finalShape = mix(finalShape, 0., grain);

  vec3 color = vec3(0.);
  float opacity = 0.;

  if (u_originalColors == true) {
    color = totalColor * finalShape;
    opacity = totalOpacity * finalShape;

    vec3 bgColor = u_colorBack.rgb * u_colorBack.a;
    color = color + bgColor * (1. - opacity);
    opacity = opacity + u_colorBack.a * (1. - opacity);
  } else {
    vec3 fgColor = u_colorFront.rgb * u_colorFront.a;
    float fgOpacity = u_colorFront.a;
    vec3 bgColor = u_colorBack.rgb * u_colorBack.a;
    float bgOpacity = u_colorBack.a;

    color = fgColor * finalShape;
    opacity = fgOpacity * finalShape;
    color += bgColor * (1. - opacity);
    opacity += bgOpacity * (1. - opacity);
  }

  float grainOverlay = valueNoise(rotate(grainUV, 1.) + vec2(3.));
  grainOverlay = mix(grainOverlay, valueNoise(rotate(grainUV, 2.) + vec2(-1.)), .5);
  grainOverlay = pow(grainOverlay, 1.3);

  float grainOverlayV = grainOverlay * 2. - 1.;
  vec3 grainOverlayColor = vec3(step(0., grainOverlayV));
  float grainOverlayStrength = u_grainOverlay * abs(grainOverlayV);
  grainOverlayStrength = pow(grainOverlayStrength, .8);
  color = mix(color, grainOverlayColor, .5 * grainOverlayStrength);

  opacity += .5 * grainOverlayStrength;
  opacity = clamp(opacity, 0., 1.);

  fragColor = vec4(color, opacity);
}
`,Et={classic:0,gooey:1,holes:2,soft:3},Dt={square:0,hex:1};function Ot(e,t){if(Object.keys(e).length!==Object.keys(t).length)return!1;for(let n in e){if(n===`colors`){let n=Array.isArray(e.colors),r=Array.isArray(t.colors);if(!n||!r){if(Object.is(e.colors,t.colors)===!1)return!1;continue}if(e.colors?.length!==t.colors?.length||!e.colors?.every((e,n)=>e===t.colors?.[n]))return!1;continue}if(Object.is(e[n],t[n])===!1)return!1}return!0}var L={name:`Default`,params:{...j,speed:1,frame:0,colors:[`#e0eaff`,`#241d9a`,`#f75092`,`#9f50d3`],distortion:.8,swirl:.1,grainMixer:0,grainOverlay:0}};({...j}),{...j},{...j};var kt=(0,N.memo)(function({speed:e=L.params.speed,frame:t=L.params.frame,colors:n=L.params.colors,distortion:r=L.params.distortion,swirl:i=L.params.swirl,grainMixer:a=L.params.grainMixer,grainOverlay:o=L.params.grainOverlay,fit:s=L.params.fit,rotation:c=L.params.rotation,scale:l=L.params.scale,originX:u=L.params.originX,originY:d=L.params.originY,offsetX:f=L.params.offsetX,offsetY:p=L.params.offsetY,worldWidth:m=L.params.worldWidth,worldHeight:h=L.params.worldHeight,...g}){let _={u_colors:n.map(k),u_colorsCount:n.length,u_distortion:r,u_swirl:i,u_grainMixer:a,u_grainOverlay:o,u_fit:_e[s],u_rotation:c,u_scale:l,u_offsetX:f,u_offsetY:p,u_originX:u,u_originY:d,u_worldWidth:m,u_worldHeight:h};return(0,P.jsx)(w,{...g,speed:e,frame:t,fragmentShader:ht,uniforms:_})},Ot),R={name:`Default`,params:{...ce,speed:1,frame:0,scale:.6,colorBack:`#000000`,colorFront:`#00b2ff`,shape:`sphere`,type:`4x4`,size:2}};({...ce}),{...ce},{...j},{...j},{...j};var At=(0,N.memo)(function({speed:e=R.params.speed,frame:t=R.params.frame,colorBack:n=R.params.colorBack,colorFront:r=R.params.colorFront,shape:i=R.params.shape,type:a=R.params.type,pxSize:o,size:s=o===void 0?R.params.size:o,fit:c=R.params.fit,scale:l=R.params.scale,rotation:u=R.params.rotation,originX:d=R.params.originX,originY:f=R.params.originY,offsetX:p=R.params.offsetX,offsetY:m=R.params.offsetY,worldWidth:h=R.params.worldWidth,worldHeight:g=R.params.worldHeight,..._}){let v={u_colorBack:k(n),u_colorFront:k(r),u_shape:_t[i],u_type:vt[a],u_pxSize:s,u_fit:_e[c],u_scale:l,u_rotation:u,u_offsetX:p,u_offsetY:m,u_originX:d,u_originY:f,u_worldWidth:h,u_worldHeight:g};return(0,P.jsx)(w,{..._,speed:e,frame:t,fragmentShader:gt,uniforms:v})}),z={name:`Default`,params:{...j,fit:`cover`,scale:.6,speed:0,frame:0,colorFront:`#9fadbc`,colorBack:`#ffffff`,contrast:.3,roughness:.4,fiber:.3,fiberSize:.2,crumples:.3,crumpleSize:.35,folds:.65,foldCount:5,fade:0,drops:.2,seed:5.8}};({...j}),{...j},{...j};var jt=(0,N.memo)(function({speed:e=z.params.speed,frame:t=z.params.frame,colorFront:n=z.params.colorFront,colorBack:r=z.params.colorBack,image:i=``,contrast:a=z.params.contrast,roughness:o=z.params.roughness,fiber:s=z.params.fiber,crumples:c=z.params.crumples,folds:l=z.params.folds,drops:u=z.params.drops,seed:d=z.params.seed,fiberScale:f,fiberSize:p=f===void 0?z.params.fiberSize:.2/f,crumplesScale:m,crumpleSize:h=m===void 0?z.params.crumpleSize:.2/m,blur:g,fade:_=g===void 0?z.params.fade:g,foldsNumber:v,foldCount:y=v===void 0?z.params.foldCount:v,fit:b=z.params.fit,scale:x=z.params.scale,rotation:S=z.params.rotation,originX:C=z.params.originX,originY:T=z.params.originY,offsetX:E=z.params.offsetX,offsetY:D=z.params.offsetY,worldWidth:ee=z.params.worldWidth,worldHeight:te=z.params.worldHeight,...ne}){let O=typeof window<`u`&&{u_noiseTexture:ae()},re={u_image:i,u_colorFront:k(n),u_colorBack:k(r),u_contrast:a,u_roughness:o,u_fiber:s,u_fiberSize:p,u_crumples:c,u_crumpleSize:h,u_foldCount:y,u_folds:l,u_fade:_,u_drops:u,u_seed:d,...O,u_fit:_e[b],u_scale:x,u_rotation:S,u_offsetX:E,u_offsetY:D,u_originX:C,u_originY:T,u_worldWidth:ee,u_worldHeight:te};return(0,P.jsx)(w,{...ne,speed:e,frame:t,fragmentShader:yt,mipmaps:[`u_image`],uniforms:re})},Ot),B={name:`Default`,params:{...j,fit:`cover`,speed:0,frame:0,colorBack:`#00000000`,colorShadow:`#000000`,colorHighlight:`#ffffff`,shadows:.25,size:.5,angle:0,distortionShape:`prism`,highlights:.1,shape:`lines`,distortion:.5,shift:0,blur:0,edges:.25,stretch:0,margin:0,marginLeft:0,marginRight:0,marginTop:0,marginBottom:0,grainMixer:0,grainOverlay:0}};({...j}),{...j},{...j};var Mt=(0,N.memo)(function({speed:e=B.params.speed,frame:t=B.params.frame,colorBack:n=B.params.colorBack,colorShadow:r=B.params.colorShadow,colorHighlight:i=B.params.colorHighlight,image:a=``,shadows:o=B.params.shadows,angle:s=B.params.angle,distortion:c=B.params.distortion,distortionShape:l=B.params.distortionShape,highlights:u=B.params.highlights,shape:d=B.params.shape,shift:f=B.params.shift,blur:p=B.params.blur,edges:m=B.params.edges,margin:h,marginLeft:g=h??B.params.marginLeft,marginRight:_=h??B.params.marginRight,marginTop:v=h??B.params.marginTop,marginBottom:y=h??B.params.marginBottom,grainMixer:b=B.params.grainMixer,grainOverlay:x=B.params.grainOverlay,stretch:S=B.params.stretch,count:C,size:T=C===void 0?B.params.size:(1/(C*1.6))**(1/6)/.7-.5,fit:E=B.params.fit,scale:D=B.params.scale,rotation:ee=B.params.rotation,originX:te=B.params.originX,originY:ne=B.params.originY,offsetX:O=B.params.offsetX,offsetY:re=B.params.offsetY,worldWidth:ie=B.params.worldWidth,worldHeight:ae=B.params.worldHeight,...oe}){let A={u_image:a,u_colorBack:k(n),u_colorShadow:k(r),u_colorHighlight:k(i),u_shadows:o,u_size:T,u_angle:s,u_distortion:c,u_shift:f,u_blur:p,u_edges:m,u_stretch:S,u_distortionShape:St[l],u_highlights:u,u_shape:xt[d],u_marginLeft:g,u_marginRight:_,u_marginTop:v,u_marginBottom:y,u_grainMixer:b,u_grainOverlay:x,u_fit:_e[E],u_scale:D,u_rotation:ee,u_offsetX:O,u_offsetY:re,u_originX:te,u_originY:ne,u_worldWidth:ie,u_worldHeight:ae};return(0,P.jsx)(w,{...oe,speed:e,frame:t,fragmentShader:bt,mipmaps:[`u_image`],uniforms:A})}),V={name:`Default`,params:{...j,fit:`cover`,speed:0,frame:0,colorFront:`#94ffaf`,colorBack:`#000c38`,colorHighlight:`#eaff94`,type:`8x8`,size:2,colorSteps:2,originalColors:!1,inverted:!1}};({...j}),{...j},{...j};var Nt=(0,N.memo)(function({speed:e=V.params.speed,frame:t=V.params.frame,colorFront:n=V.params.colorFront,colorBack:r=V.params.colorBack,colorHighlight:i=V.params.colorHighlight,image:a=``,type:o=V.params.type,colorSteps:s=V.params.colorSteps,originalColors:c=V.params.originalColors,inverted:l=V.params.inverted,pxSize:u,size:d=u===void 0?V.params.size:u,fit:f=V.params.fit,scale:p=V.params.scale,rotation:m=V.params.rotation,originX:h=V.params.originX,originY:g=V.params.originY,offsetX:_=V.params.offsetX,offsetY:v=V.params.offsetY,worldWidth:y=V.params.worldWidth,worldHeight:b=V.params.worldHeight,...x}){let S={u_image:a,u_colorFront:k(n),u_colorBack:k(r),u_colorHighlight:k(i),u_type:vt[o],u_pxSize:d,u_colorSteps:s,u_originalColors:c,u_inverted:l,u_fit:_e[f],u_rotation:m,u_scale:p,u_offsetX:_,u_offsetY:v,u_originX:h,u_originY:g,u_worldWidth:y,u_worldHeight:b};return(0,P.jsx)(w,{...x,speed:e,frame:t,fragmentShader:Ct,uniforms:S})},Ot),H={name:`Default`,params:{...j,scale:1,fit:`contain`,speed:0,frame:0,spread:.6,bias:1,angle:0,perspective:.1,count:35,dispersion:1,dispersionShift:0,dispersionColor:.6,focusCenter:.8,focusEdges:1,swirl:.35,noise:0,noiseFrequency:.25,noiseOffset:0,lensBulge:0,lensCircle:0,grainMixer:0,grainOverlay:0,imageX:0,imageY:0}};({...j}),{...j},{...j};var Pt=(0,N.memo)(function({speed:e=H.params.speed,frame:t=H.params.frame,image:n=``,spread:r=H.params.spread,bias:i=H.params.bias,angle:a=H.params.angle,perspective:o=H.params.perspective,count:s=H.params.count,dispersion:c=H.params.dispersion,dispersionShift:l=H.params.dispersionShift,dispersionColor:u=H.params.dispersionColor,focusCenter:d=H.params.focusCenter,focusEdges:f=H.params.focusEdges,swirl:p=H.params.swirl,noise:m=H.params.noise,noiseFrequency:h=H.params.noiseFrequency,noiseOffset:g=H.params.noiseOffset,lensBulge:_=H.params.lensBulge,lensCircle:v=H.params.lensCircle,grainMixer:y=H.params.grainMixer,grainOverlay:b=H.params.grainOverlay,imageX:x=H.params.imageX,imageY:S=H.params.imageY,fit:C=H.params.fit,scale:T=H.params.scale,rotation:E=H.params.rotation,originX:D=H.params.originX,originY:ee=H.params.originY,offsetX:te=H.params.offsetX,offsetY:ne=H.params.offsetY,worldWidth:O=H.params.worldWidth,worldHeight:re=H.params.worldHeight,...ie}){let k={u_image:n,u_spread:r,u_bias:i,u_angle:a,u_perspective:o,u_count:s,u_dispersion:c,u_dispersionShift:l,u_dispersionColor:u,u_focusCenter:d,u_focusEdges:f,u_swirl:p,u_noise:m,u_noiseFrequency:h,u_noiseOffset:g,u_lensBulge:_,u_lensCircle:v,u_grainMixer:y,u_grainOverlay:b,u_imageX:x,u_imageY:S,u_fit:_e[C],u_rotation:E,u_scale:T,u_offsetX:te,u_offsetY:ne,u_originX:D,u_originY:ee,u_worldWidth:O,u_worldHeight:re};return(0,P.jsx)(w,{...ie,speed:e,frame:t,fragmentShader:wt,mipmaps:[`u_image`],uniforms:k})},Ot),U={name:`Default`,params:{...j,fit:`cover`,speed:0,frame:0,colorBack:`#f2f1e8`,colorFront:`#2b2b2b`,size:.5,radius:1.25,contrast:.4,originalColors:!1,inverted:!1,grainMixer:.2,grainOverlay:.2,grainSize:.5,grid:`hex`,type:`gooey`}};({...j}),{...j},{...j};var Ft=(0,N.memo)(function({speed:e=U.params.speed,frame:t=U.params.frame,colorFront:n=U.params.colorFront,colorBack:r=U.params.colorBack,image:i=``,size:a=U.params.size,radius:o=U.params.radius,contrast:s=U.params.contrast,originalColors:c=U.params.originalColors,inverted:l=U.params.inverted,grainMixer:u=U.params.grainMixer,grainOverlay:d=U.params.grainOverlay,grainSize:f=U.params.grainSize,grid:p=U.params.grid,type:m=U.params.type,fit:h=U.params.fit,scale:g=U.params.scale,rotation:_=U.params.rotation,originX:v=U.params.originX,originY:y=U.params.originY,offsetX:b=U.params.offsetX,offsetY:x=U.params.offsetY,worldWidth:S=U.params.worldWidth,worldHeight:C=U.params.worldHeight,...T}){let E={u_image:i,u_colorFront:k(n),u_colorBack:k(r),u_size:a,u_radius:o,u_contrast:s,u_originalColors:c,u_inverted:l,u_grainMixer:u,u_grainOverlay:d,u_grainSize:f,u_grid:Dt[p],u_type:Et[m],u_fit:_e[h],u_rotation:_,u_scale:g,u_offsetX:b,u_offsetY:x,u_originX:v,u_originY:y,u_worldWidth:S,u_worldHeight:C};return(0,P.jsx)(w,{...T,speed:e,frame:t,fragmentShader:Tt,uniforms:E})},Ot),It=Object.freeze({antialias:!1,depth:!1}),Lt=e=>(t=>{if(e.current=t,t)return()=>{e.current=null;let n=t.paperShaderMount?.canvasElement;if(!n)return;let r=n.getContext(`webgl2`);queueMicrotask(()=>{!r||n.isConnected||r.isContextLost()||r.getExtension(`WEBGL_lose_context`)?.loseContext()})}}),Rt=921600,zt=0,W=e=>Math.min(1,Math.max(0,e/255)),Bt=e=>Math.min(2,Math.max(0,e)),Vt=e=>Math.min(1,Math.max(0,e)),Ht=(e,t,n)=>e+(t-e)*n,Ut=(e,t,n,r,i)=>(W(e)*.22+W(t)*.18+W(n)*.22+W(r)*.28+W(i)*.1)**.55,Wt=(e,t,n)=>Math.max(n*.84,Vt((e-t)*7)),Gt=(e,t)=>Vt(e*.42+t*.85),Kt=(e,t,n)=>n?Gt(e,t):Vt(e),qt=(e,t,n,r)=>Bt(r?e*zt:Ht(e,t,n)),Jt=(e,t,n)=>{let r=e[0]??t.secondaryColor;if(n===`cover-only`){let t=e[1]??r,n=e[2]??t;return{ditheringBack:n,ditheringFront:r,mesh:[r,t,n,e[3]??r,e[4]??t,e[5]??n]}}let i=e[1]??t.primaryColor,a=e[2]??r,o=e[3]??i;return{ditheringBack:t.backgroundColor,ditheringFront:r,mesh:[r,i,a,o,t.backgroundColor,t.accentColor]}},Yt=N.memo(({theme:e,coverUrl:r,audioPower:i,audioBands:a,staticMode:o,paused:s,tuning:c})=>{let l=(0,N.useRef)(null),u=(0,N.useRef)(null),d=(0,N.useMemo)(()=>Lt(l),[]),f=(0,N.useMemo)(()=>Lt(u),[]),p=(0,N.useRef)(null),m=(0,N.useRef)(null),h=(0,N.useRef)(s),[g,_]=(0,N.useState)([]),v=c??Ee,y=v.displayMode!==`mesh`,b=v.displayMode!==`dithering`;h.current=s,(0,N.useEffect)(()=>{let e=!0;return r?(be(r,6).then(t=>{e&&_(t)}),()=>{e=!1}):(_([]),()=>{e=!1})},[r]);let x=(0,N.useMemo)(()=>Jt(g,e,v.colorSource),[g,e,v.colorSource]);return(0,N.useEffect)(()=>{let e=l.current?.paperShaderMount,r=u.current?.paperShaderMount;if(o){e?.setSpeed(0),r?.setSpeed(0);return}let c=0,d=new WeakMap,f=(e,t,n)=>{let r=d.get(e);r||(r={},d.set(e,r)),r[t]!==n&&(r[t]=n,e.style[t]=n)},g=0,_=0,y=0,x=0,C=0,w=0,T=()=>{let e=h.current,n=e?0:W(i.get()),r=e?0:W(a.bass.get()),o=e?0:Ut(a.bass.get(),a.lowMid.get(),a.mid.get(),a.vocal.get(),a.treble.get()),s=e?0:W(Math.max(a.mid.get(),a.vocal.get()));g=Ht(g,n,.12),_=Ht(_,r,.16),y=Ht(y,s,.13),w=v.enhancedBeatResponse?Wt(o,C,w):0,C=o;let d=Kt(o,w,v.enhancedBeatResponse);x=Ht(x,d,d>x?.42:.14);let E=l.current?.paperShaderMount,D=u.current?.paperShaderMount;if(E){let t=qt(v.ditheringSpeed,v.ditheringAudioSpeed,x,e);E.setSpeed(t),S(E,{u_pxSize:Math.max(.5,v.ditheringSize-_*v.ditheringSize*.34)},t!==0)}if(D){let t=qt(v.meshSpeed,v.meshAudioSpeed,x,e);D.setSpeed(t),S(D,{u_distortion:v.meshDistortion+g*.62,u_swirl:v.meshSwirl+y*.38},t!==0)}p.current&&(f(p.current,`opacity`,b?`${Math.min(1,v.ditheringOpacity+_*.25)}`:`1`),f(p.current,`transform`,`scale(${1.015+_*.025})`)),m.current&&(f(m.current,`filter`,`saturate(${1.04+y*.34}) brightness(${.94+g*.16})`),f(m.current,`transform`,`scale(${1.025+g*.018})`)),e||(c=t(T))};return s||(c=t(T)),()=>n(c)},[a,i,b,o,v,s]),(0,P.jsxs)(`div`,{className:`absolute inset-0 z-0 overflow-hidden`,style:{backgroundColor:e.backgroundColor,pointerEvents:`none`},children:[b&&(0,P.jsx)(`div`,{ref:m,className:`absolute inset-0`,style:{transform:`scale(1.025)`,transformOrigin:`center`},children:(0,P.jsx)(kt,{ref:f,width:`100%`,height:`100%`,colors:x.mesh,distortion:v.meshDistortion,swirl:v.meshSwirl,grainMixer:0,grainOverlay:.01,speed:o?0:qt(v.meshSpeed,v.meshAudioSpeed,0,s),minPixelRatio:1,maxPixelCount:Rt,webGlContextAttributes:It,style:{width:`100%`,height:`100%`}})}),y&&(0,P.jsx)(`div`,{ref:p,className:`absolute inset-0`,style:{mixBlendMode:b?`soft-light`:`normal`,opacity:b?v.ditheringOpacity:1,transform:`scale(1.015)`,transformOrigin:`center`},children:(0,P.jsx)(At,{ref:d,width:`100%`,height:`100%`,colorBack:x.ditheringBack,colorFront:x.ditheringFront,shape:`warp`,type:`4x4`,size:v.ditheringSize,speed:o?0:qt(v.ditheringSpeed,v.ditheringAudioSpeed,0,s),minPixelRatio:1,maxPixelCount:Rt,webGlContextAttributes:It,style:{width:`100%`,height:`100%`}})}),v.overlayEnabled&&v.overlayOpacity>0&&(0,P.jsx)(`div`,{className:`absolute inset-0`,style:{backgroundColor:e.backgroundColor,opacity:v.overlayOpacity}})]})}),G=({label:e,value:t,min:n,max:r,step:i,format:a=e=>e.toFixed(1),rangeInputClass:o,theme:s,onChange:c,onPointerDown:l,onPointerUp:u,disabled:d=!1})=>(0,P.jsxs)(`label`,{className:`block space-y-2`,children:[(0,P.jsxs)(`span`,{className:`flex justify-between gap-3 text-sm`,style:{color:s.primaryColor},children:[(0,P.jsx)(`span`,{children:e}),(0,P.jsx)(`span`,{className:`font-mono opacity-70`,children:a(t)})]}),(0,P.jsx)(`input`,{type:`range`,min:n,max:r,step:i,value:t,disabled:d,onChange:e=>c(Number(e.target.value)),onPointerDown:l,onPointerUp:u,className:o})]}),Xt=({t:e,isDaylight:t,theme:n,controlCardBg:r,rangeInputClass:i,tuning:a,onTuningChange:o,onSliderPointerDown:s,onSliderCommit:c})=>{let l=A(n.secondaryColor,t?.18:.16),u=A(n.accentColor,t?.1:.16),d=[[`dithering`,e(`options.latentDisplayDithering`)],[`mesh`,e(`options.latentDisplayMesh`)],[`both`,e(`options.latentDisplayBoth`)]],f=[[`cover-theme`,e(`options.latentColorSourceCoverTheme`)],[`cover-only`,e(`options.latentColorSourceCoverOnly`)]],p={rangeInputClass:i,theme:n,onPointerDown:s,onPointerUp:c};return(0,P.jsxs)(`div`,{className:`rounded-[24px] border p-4 space-y-5`,style:{backgroundColor:r,borderColor:l},children:[(0,P.jsxs)(`div`,{className:`space-y-1`,children:[(0,P.jsx)(`div`,{className:`text-sm font-medium`,style:{color:n.primaryColor},children:e(`options.latentBackgroundSettings`)}),(0,P.jsx)(`div`,{className:`text-xs opacity-70`,style:{color:n.secondaryColor},children:e(`options.latentBackgroundSettingsDesc`)})]}),(0,P.jsxs)(`div`,{className:`space-y-2`,children:[(0,P.jsx)(`div`,{className:`text-sm`,style:{color:n.primaryColor},children:e(`options.latentDisplayMode`)}),(0,P.jsx)(`div`,{className:`grid grid-cols-3 gap-2`,children:d.map(([e,t])=>(0,P.jsx)(`button`,{type:`button`,onClick:()=>o?.({displayMode:e}),className:`rounded-xl border px-2 py-2 text-xs`,style:{borderColor:a.displayMode===e?n.accentColor:l,backgroundColor:a.displayMode===e?u:`transparent`,color:n.primaryColor},children:t},e))})]}),(0,P.jsxs)(`div`,{className:`space-y-2`,children:[(0,P.jsx)(`div`,{className:`text-sm`,style:{color:n.primaryColor},children:e(`options.latentColorSource`)}),(0,P.jsx)(`div`,{className:`grid grid-cols-2 gap-2`,children:f.map(([e,t])=>(0,P.jsx)(`button`,{type:`button`,onClick:()=>o?.({colorSource:e}),className:`rounded-xl border px-2 py-2 text-xs`,style:{borderColor:a.colorSource===e?n.accentColor:l,backgroundColor:a.colorSource===e?u:`transparent`,color:n.primaryColor},children:t},e))})]}),(0,P.jsx)(F,{label:e(`options.latentDynamicOnlyInPlayer`),description:e(`options.latentDynamicOnlyInPlayerDesc`),checked:a.dynamicOnlyInPlayer,onChange:e=>o?.({dynamicOnlyInPlayer:e}),theme:n}),(0,P.jsx)(F,{label:e(`options.latentEnhancedBeatResponse`),description:e(`options.latentEnhancedBeatResponseDesc`),checked:a.enhancedBeatResponse,onChange:e=>o?.({enhancedBeatResponse:e}),theme:n}),(0,P.jsxs)(`div`,{className:`space-y-3 rounded-2xl border p-3`,style:{borderColor:l},children:[(0,P.jsx)(F,{label:e(`options.nomandBackgroundOverlay`),description:e(`options.nomandBackgroundOverlayDesc`),checked:a.overlayEnabled,onChange:e=>o?.({overlayEnabled:e}),theme:n}),(0,P.jsx)(`div`,{className:a.overlayEnabled?``:`opacity-45`,children:(0,P.jsx)(G,{...p,label:e(`options.nomandBackgroundOverlayOpacity`),value:a.overlayOpacity,disabled:!a.overlayEnabled,min:0,max:1,step:.05,format:e=>`${Math.round(e*100)}%`,onChange:e=>o?.({overlayOpacity:e})})})]}),(0,P.jsxs)(`div`,{className:`space-y-4 rounded-2xl border p-3`,style:{borderColor:l},children:[(0,P.jsx)(`div`,{className:`text-xs font-medium uppercase tracking-[0.2em]`,style:{color:n.secondaryColor},children:e(`options.latentDitheringGroup`)}),(0,P.jsx)(G,{...p,label:e(`options.latentBaseSpeed`),value:a.ditheringSpeed,min:0,max:2,step:.1,onChange:e=>o?.({ditheringSpeed:e})}),(0,P.jsx)(G,{...p,label:e(`options.latentAudioSpeed`),value:a.ditheringAudioSpeed,min:0,max:2,step:.1,onChange:e=>o?.({ditheringAudioSpeed:e})}),(0,P.jsx)(G,{...p,label:e(`options.latentDitheringSize`),value:a.ditheringSize,min:.5,max:8,step:.25,onChange:e=>o?.({ditheringSize:e})}),(0,P.jsx)(G,{...p,label:e(`options.latentDitheringOpacity`),value:a.ditheringOpacity,min:0,max:1,step:.05,format:e=>`${Math.round(e*100)}%`,onChange:e=>o?.({ditheringOpacity:e})})]}),(0,P.jsxs)(`div`,{className:`space-y-4 rounded-2xl border p-3`,style:{borderColor:l},children:[(0,P.jsx)(`div`,{className:`text-xs font-medium uppercase tracking-[0.2em]`,style:{color:n.secondaryColor},children:e(`options.latentMeshGroup`)}),(0,P.jsx)(G,{...p,label:e(`options.latentBaseSpeed`),value:a.meshSpeed,min:0,max:2,step:.1,onChange:e=>o?.({meshSpeed:e})}),(0,P.jsx)(G,{...p,label:e(`options.latentAudioSpeed`),value:a.meshAudioSpeed,min:0,max:2,step:.1,onChange:e=>o?.({meshAudioSpeed:e})}),(0,P.jsx)(G,{...p,label:e(`options.latentMeshDistortion`),value:a.meshDistortion,min:0,max:2,step:.05,onChange:e=>o?.({meshDistortion:e})}),(0,P.jsx)(G,{...p,label:e(`options.latentMeshSwirl`),value:a.meshSwirl,min:0,max:1,step:.05,onChange:e=>o?.({meshSwirl:e})})]})]})},Zt=i({default:()=>en}),Qt=[`dithering`,`mesh`,`both`],$t={dithering:`options.latentDisplayDithering`,mesh:`options.latentDisplayMesh`,both:`options.latentDisplayBoth`},en=qe({mode:`latent`,order:35,labelKey:`options.visualizerBackgroundModeLatent`,labelFallback:`Latent`,render:({config:e,theme:t,coverUrl:n,audioPower:r,audioBands:i,staticMode:a,paused:o})=>(0,P.jsx)(Yt,{theme:t,coverUrl:n,audioPower:r,audioBands:i,staticMode:a,paused:o,tuning:e?.latent?.tuning}),renderSettingsPanel:({config:e,actions:t,...n})=>(0,P.jsx)(Xt,{...n,tuning:e?.latent?.tuning??Ee,onTuningChange:t?.latent?.onTuningChange}),renderQuickControls:({config:e,actions:t,t:n,isDaylight:r,theme:i})=>{let a=e?.latent?.tuning??Ee,o=n($t[a.displayMode]);return(0,P.jsxs)(P.Fragment,{children:[(0,P.jsx)(Je,{isDaylight:r,label:o,title:`${n(`options.latentDisplayMode`)}: ${o}`,onClick:()=>{let e=Qt.indexOf(a.displayMode);t?.latent?.onTuningChange?.({displayMode:Qt[(e+1)%Qt.length]})}}),(0,P.jsx)(Ye,{active:a.overlayEnabled,theme:i,label:n(`options.nomandBackgroundOverlay`),onToggle:()=>t?.latent?.onTuningChange?.({overlayEnabled:!a.overlayEnabled}),children:(0,P.jsx)(l,{size:14})})]})},resetSettings:e=>e?.latent?.onResetTuning?.()}),tn=({children:e,theme:t})=>(0,P.jsx)(`div`,{className:`text-xs font-medium uppercase tracking-[0.24em] opacity-45`,style:{color:t.secondaryColor},children:e}),nn=({label:e,value:t,options:n,onChange:r,isDaylight:i,theme:a})=>(0,P.jsxs)(`div`,{className:`space-y-2.5`,children:[(0,P.jsx)(tn,{theme:a,children:e}),(0,P.jsx)(`div`,{className:`flex flex-wrap gap-2`,children:n.map(e=>{let n=e.value===t;return(0,P.jsx)(`button`,{type:`button`,onClick:()=>{e.disabled||r(e.value)},disabled:e.disabled,className:`rounded-full border px-3 py-2 text-sm transition-all disabled:cursor-not-allowed disabled:opacity-45`,style:{color:e.disabled?A(a.secondaryColor,.72):a.primaryColor,borderColor:n?a.accentColor:A(a.secondaryColor,i?.18:.14),backgroundColor:n?A(a.accentColor,i?.1:.16):A(a.backgroundColor,i?.24:.34),boxShadow:n?`inset 0 0 0 1px ${a.accentColor}`:`none`},children:e.label},String(e.value))})})]}),rn=({label:e,valueLabel:t,value:n,min:r,max:i,step:a,onChange:o,rangeInputClass:s,onSliderPointerDown:c,onSliderCommit:l})=>(0,P.jsxs)(`div`,{className:`space-y-2`,children:[(0,P.jsxs)(`div`,{className:`flex items-center justify-between gap-3 text-sm`,style:{color:`var(--text-primary)`},children:[(0,P.jsx)(`span`,{children:e}),(0,P.jsx)(`span`,{className:`font-mono opacity-70`,style:{color:`var(--text-secondary)`},children:t})]}),(0,P.jsx)(`input`,{type:`range`,min:r,max:i,step:a,value:n,onChange:e=>o(parseFloat(e.target.value)),onPointerDown:c,onPointerUp:l,onPointerCancel:l,onBlur:l,className:s})]}),an=(e,t,n,r)=>Number.isFinite(e)?Math.min(n,Math.max(t,e)):r,on=e=>{let t=e.trim().replace(/^#/,``);return/^[0-9a-fA-F]{6}$/.test(t)?`#${t.toLowerCase()}`:null},sn=({t:e,isDaylight:t,theme:n,controlCardBg:r,rangeInputClass:i,tuning:a=M,onTuningChange:o,monetBackgroundImage:s,onUploadMonetBackgroundImage:l,onClearMonetBackgroundImage:u,isLoadingMonetBackgroundImage:f=!1,onSliderPointerDown:p,onSliderCommit:m})=>{let h=(0,N.useRef)(null),[g,_]=(0,N.useState)(null),v={backgroundSource:a.backgroundSource??M.backgroundSource,backgroundLayout:a.backgroundLayout??M.backgroundLayout,backgroundBlurPx:an(a.backgroundBlurPx??M.backgroundBlurPx,0,60,M.backgroundBlurPx),backgroundOverlayOpacity:an(a.backgroundOverlayOpacity??M.backgroundOverlayOpacity,0,1,M.backgroundOverlayOpacity),backgroundGrayscale:an(a.backgroundGrayscale??M.backgroundGrayscale,0,1,M.backgroundGrayscale),backgroundSaturation:an(a.backgroundSaturation??M.backgroundSaturation,0,2,M.backgroundSaturation),backgroundWash:an(a.backgroundWash??M.backgroundWash,0,1,M.backgroundWash),backgroundHalfPaneOffsetX:an(a.backgroundHalfPaneOffsetX??M.backgroundHalfPaneOffsetX,-40,40,M.backgroundHalfPaneOffsetX),backgroundWashColorMode:a.backgroundWashColorMode??M.backgroundWashColorMode,backgroundWashCustomColor:on(a.backgroundWashCustomColor)??M.backgroundWashCustomColor,backgroundDriftEnabled:a.backgroundDriftEnabled??M.backgroundDriftEnabled,backgroundDriftStrength:an(a.backgroundDriftStrength??M.backgroundDriftStrength,0,1,M.backgroundDriftStrength),backgroundStreaksEnabled:a.backgroundStreaksEnabled??M.backgroundStreaksEnabled},y=(0,N.useMemo)(()=>[{value:`cover-derived`,label:e(`options.monetBackgroundSourceCover`)},{value:`uploaded-global`,label:e(`options.monetBackgroundSourceUploaded`),disabled:!s&&!f}],[f,s,e]),b=(0,N.useMemo)(()=>[{value:`half-pane-gradient`,label:e(`options.monetLayoutHalfPane`)},{value:`full-overlay`,label:e(`options.monetLayoutFullOverlay`)}],[e]),x=(0,N.useMemo)(()=>[{value:`theme`,label:e(`options.monetBackgroundWashTheme`)},{value:`custom`,label:e(`options.monetBackgroundWashCustom`)}],[e]),S=async t=>{let n=Array.from(t.target.files??[]);if(t.target.value=``,_(null),!n.length||!l)return;let r=await l(n);r.ok?(o?.({backgroundSource:`uploaded-global`}),_(n[0].name)):_(r.error||e(`options.monetUploadBackground`))};return(0,P.jsxs)(`div`,{className:`rounded-[24px] border p-4 space-y-4`,style:{backgroundColor:r,borderColor:A(n.secondaryColor,.16)},children:[(0,P.jsxs)(`div`,{className:`space-y-1`,children:[(0,P.jsx)(`div`,{className:`text-sm font-medium`,style:{color:n.primaryColor},children:e(`options.monetBackgroundSettings`)}),(0,P.jsx)(`div`,{className:`text-xs opacity-70`,style:{color:n.secondaryColor},children:e(`options.monetBackgroundSettingsDesc`)})]}),(0,P.jsxs)(`div`,{className:`space-y-3.5 rounded-[18px] border border-white/5 p-3.5 bg-black/5 dark:bg-white/5`,children:[(0,P.jsx)(`div`,{className:`text-xs font-semibold uppercase tracking-wider opacity-65`,style:{color:n.accentColor},children:e(`options.monetGroupBackgroundSource`)}),(0,P.jsx)(nn,{label:e(`options.monetBackgroundSource`),value:v.backgroundSource,options:y,onChange:e=>o?.({backgroundSource:e}),isDaylight:t,theme:n}),(0,P.jsxs)(`div`,{className:`space-y-2.5`,children:[(0,P.jsx)(tn,{theme:n,children:e(`options.monetUploadBackground`)}),(0,P.jsxs)(`div`,{className:`flex flex-wrap items-center gap-2`,children:[(0,P.jsxs)(`button`,{type:`button`,onClick:()=>h.current?.click(),disabled:f||!l,className:`inline-flex items-center gap-2 rounded-full border px-3 py-2 text-sm transition-all disabled:cursor-not-allowed disabled:opacity-45`,style:{color:n.primaryColor,borderColor:A(n.secondaryColor,t?.18:.14),backgroundColor:A(n.backgroundColor,t?.24:.34)},children:[(0,P.jsx)(d,{size:15}),(0,P.jsx)(`span`,{children:e(`options.monetUploadBackground`)})]}),(0,P.jsxs)(`button`,{type:`button`,onClick:()=>void u?.(),disabled:!s||!u,className:`inline-flex items-center gap-2 rounded-full border px-3 py-2 text-sm transition-all disabled:cursor-not-allowed disabled:opacity-45`,style:{color:n.primaryColor,borderColor:A(n.secondaryColor,t?.18:.14),backgroundColor:A(n.backgroundColor,t?.24:.34)},children:[(0,P.jsx)(c,{size:15}),(0,P.jsx)(`span`,{children:e(`options.monetClearBackground`)})]})]}),(0,P.jsx)(`div`,{className:`text-xs opacity-60`,style:{color:`var(--text-secondary)`},children:g||s?.name||`-`}),(0,P.jsx)(`input`,{ref:h,type:`file`,accept:`.png,.jpg,.jpeg,.gif,.webp,.svg,image/*`,className:`hidden`,onChange:e=>void S(e)})]})]}),(0,P.jsxs)(`div`,{className:`space-y-3.5 rounded-[18px] border border-white/5 p-3.5 bg-black/5 dark:bg-white/5`,children:[(0,P.jsx)(`div`,{className:`text-xs font-semibold uppercase tracking-wider opacity-65`,style:{color:n.accentColor},children:e(`options.monetGroupLayoutPosition`)}),(0,P.jsx)(nn,{label:e(`options.monetBackgroundLayout`),value:v.backgroundLayout,options:b,onChange:e=>o?.({backgroundLayout:e}),isDaylight:t,theme:n}),v.backgroundLayout===`half-pane-gradient`&&(0,P.jsx)(rn,{label:e(`options.monetHalfPaneOffsetX`),valueLabel:`${Math.round(v.backgroundHalfPaneOffsetX)}%`,min:-40,max:40,step:2,value:v.backgroundHalfPaneOffsetX,onChange:e=>o?.({backgroundHalfPaneOffsetX:e}),rangeInputClass:i,onSliderPointerDown:p,onSliderCommit:m}),(0,P.jsx)(F,{label:e(`options.monetBackgroundDriftEnabled`),description:e(`options.monetBackgroundDriftEnabledDesc`),checked:v.backgroundDriftEnabled,onChange:e=>o?.({backgroundDriftEnabled:e}),theme:n}),v.backgroundDriftEnabled&&(0,P.jsx)(rn,{label:e(`options.monetBackgroundDriftStrength`),valueLabel:`${Math.round(v.backgroundDriftStrength*100)}%`,min:0,max:1,step:.05,value:v.backgroundDriftStrength,onChange:e=>o?.({backgroundDriftStrength:e}),rangeInputClass:i,onSliderPointerDown:p,onSliderCommit:m})]}),(0,P.jsxs)(`div`,{className:`space-y-3.5 rounded-[18px] border border-white/5 p-3.5 bg-black/5 dark:bg-white/5`,children:[(0,P.jsx)(`div`,{className:`text-xs font-semibold uppercase tracking-wider opacity-65`,style:{color:n.accentColor},children:e(`options.monetGroupFiltersPostProcessing`)}),(0,P.jsx)(rn,{label:e(`options.monetBackgroundBlur`),valueLabel:`${Math.round(v.backgroundBlurPx)}px`,min:0,max:60,step:2,value:v.backgroundBlurPx,onChange:e=>o?.({backgroundBlurPx:e}),rangeInputClass:i,onSliderPointerDown:p,onSliderCommit:m}),(0,P.jsx)(rn,{label:e(`options.monetBackgroundSaturation`),valueLabel:`${Math.round(v.backgroundSaturation*100)}%`,min:0,max:2,step:.05,value:v.backgroundSaturation,onChange:e=>o?.({backgroundSaturation:e}),rangeInputClass:i,onSliderPointerDown:p,onSliderCommit:m}),(0,P.jsx)(rn,{label:e(`options.monetBackgroundGrayscale`),valueLabel:`${Math.round(v.backgroundGrayscale*100)}%`,min:0,max:1,step:.02,value:v.backgroundGrayscale,onChange:e=>o?.({backgroundGrayscale:e}),rangeInputClass:i,onSliderPointerDown:p,onSliderCommit:m})]}),(0,P.jsxs)(`div`,{className:`space-y-3.5 rounded-[18px] border border-white/5 p-3.5 bg-black/5 dark:bg-white/5`,children:[(0,P.jsx)(`div`,{className:`text-xs font-semibold uppercase tracking-wider opacity-65`,style:{color:n.accentColor},children:e(`options.monetGroupColorTintWash`)}),(0,P.jsx)(rn,{label:e(`options.monetBackgroundOverlayOpacity`),valueLabel:`${Math.round(v.backgroundOverlayOpacity*100)}%`,min:0,max:1,step:.02,value:v.backgroundOverlayOpacity,onChange:e=>o?.({backgroundOverlayOpacity:e}),rangeInputClass:i,onSliderPointerDown:p,onSliderCommit:m}),(0,P.jsx)(rn,{label:e(`options.monetBackgroundWash`),valueLabel:`${Math.round(v.backgroundWash*100)}%`,min:0,max:1,step:.02,value:v.backgroundWash,onChange:e=>o?.({backgroundWash:e}),rangeInputClass:i,onSliderPointerDown:p,onSliderCommit:m}),(0,P.jsx)(F,{label:e(`options.monetBackgroundStreaksEnabled`),description:e(`options.monetBackgroundStreaksEnabledDesc`),checked:v.backgroundStreaksEnabled,onChange:e=>o?.({backgroundStreaksEnabled:e}),theme:n}),(0,P.jsx)(nn,{label:e(`options.monetBackgroundWashColorMode`),value:v.backgroundWashColorMode,options:x,onChange:e=>o?.({backgroundWashColorMode:e}),isDaylight:t,theme:n}),v.backgroundWashColorMode===`custom`&&(0,P.jsxs)(`div`,{className:`space-y-3 rounded-[20px] border p-3`,style:{borderColor:A(n.secondaryColor,.14),backgroundColor:A(n.backgroundColor,.2)},children:[(0,P.jsxs)(`div`,{className:`flex items-center justify-between gap-3`,children:[(0,P.jsx)(`div`,{className:`text-sm`,style:{color:n.primaryColor},children:e(`options.monetBackgroundWashCustomColor`)}),(0,P.jsx)(`div`,{className:`rounded-full px-3 py-1 text-xs font-mono`,style:{color:n.backgroundColor,backgroundColor:v.backgroundWashCustomColor},children:v.backgroundWashCustomColor.toUpperCase()})]}),(0,P.jsx)(re,{color:v.backgroundWashCustomColor,onChange:e=>o?.({backgroundWashCustomColor:e}),style:{width:`100%`,height:180}})]})]})]})},cn=1920,ln=1080,un=new Map,dn={r:10,g:10,b:12},fn={r:245,g:245,b:245},K=(e,t,n)=>Math.min(n,Math.max(t,e)),q=(e,t,n)=>e+(t-e)*n,pn=(e,t,n)=>.2126*e+.7152*t+.0722*n,mn=(e,t)=>pn(e.r,e.g,e.b)<=pn(t.r,t.g,t.b)?{shadow:e,highlight:t}:{shadow:t,highlight:e},hn=({coverUrl:e,monetBackgroundImage:t,tuning:n})=>n.backgroundSource===`uploaded-global`?t?.url??e??null:e??t?.url??null,gn=async e=>{let t=new Image;(e.startsWith(`http://`)||e.startsWith(`https://`))&&(t.crossOrigin=`anonymous`),t.decoding=`async`;let n=new Promise((n,r)=>{t.onload=()=>n(),t.onerror=()=>r(Error(`Failed to load image: ${e}`))});t.src=e;try{await t.decode()}catch{await n}return t},_n=(e,t,n)=>{let r=e[t];return typeof r==`number`&&Number.isFinite(r)?r:n},vn=(e,t,n,r)=>{let i=_n(t,`width`,n),a=_n(t,`height`,r);if(!i||!a)return;let o=Math.max(n/i,r/a),s=i*o,c=a*o,l=(n-s)/2,u=(r-c)/2;e.drawImage(t,l,u,s,c)},yn=(e,t)=>{let n=Te(e);return n?{r:K(n.r,0,255),g:K(n.g,0,255),b:K(n.b,0,255)}:t},bn=(e,t,n,r)=>{let{shadow:i,highlight:a}=mn(t,r);if(e<=.55){let t=e/.55;return{r:q(i.r,n.r,t),g:q(i.g,n.g,t),b:q(i.b,n.b,t)}}let o=(e-.55)/.45;return{r:q(n.r,a.r,o),g:q(n.g,a.g,o),b:q(n.b,a.b,o)}},xn=(e,t,n,r,i)=>{let a=K(i.backgroundGrayscale,0,1),o=K(i.backgroundSaturation,0,2),s=K(i.backgroundWash,0,1);if(a<=0&&Math.abs(o-1)<.001&&s<=0)return;let c=e.getImageData(0,0,t,n),l=c.data,u=yn(r.backgroundColor,dn),d=yn(r.accentColor,u),f=yn(r.primaryColor,fn),p=yn(i.backgroundWashCustomColor,d),m=i.backgroundWashColorMode===`custom`?p:d;for(let e=0;e<l.length;e+=4){let t=l[e],n=l[e+1],r=l[e+2];if(l[e+3]===0)continue;let i=pn(t,n,r);if(a>0&&(t=q(t,i,a),n=q(n,i,a),r=q(r,i,a)),Math.abs(o-1)>=.001){let e=pn(t,n,r);t=e+(t-e)*o,n=e+(n-e)*o,r=e+(r-e)*o}if(s>0){let e=bn(K(i/255,0,1),u,m,f);t=q(t,e.r,s),n=q(n,e.g,s),r=q(r,e.b,s)}l[e]=Math.round(K(t,0,255)),l[e+1]=Math.round(K(n,0,255)),l[e+2]=Math.round(K(r,0,255))}e.putImageData(c,0,0)},Sn=(e,t,n,r,i)=>{let a=K(i.backgroundOverlayOpacity,0,1),o=e.createLinearGradient(0,0,t,n);o.addColorStop(0,A(r.accentColor,.08+a*.62)),o.addColorStop(.44,A(r.backgroundColor,.16+a*.58)),o.addColorStop(1,A(r.primaryColor,.06+a*.36)),e.fillStyle=o,e.fillRect(0,0,t,n);let s=e.createRadialGradient(t*.18,n*.34,0,t*.18,n*.34,t*.55);s.addColorStop(0,A(r.accentColor,a*.42)),s.addColorStop(1,A(r.backgroundColor,0)),e.fillStyle=s,e.fillRect(0,0,t,n);let c=e.createLinearGradient(t*.45,0,t,0);if(c.addColorStop(0,A(r.backgroundColor,0)),c.addColorStop(1,A(r.backgroundColor,.18+a*.38)),e.fillStyle=c,e.fillRect(0,0,t,n),i.backgroundStreaksEnabled!==!1){e.fillStyle=A(r.backgroundColor,.1+a*.08);for(let r=0;r<18;r+=1){let i=r*127%t,a=r*211%n-40;e.fillRect(i,a,1,n*.28)}}},Cn=({coverUrl:e,monetBackgroundImage:t,theme:n,tuning:r})=>JSON.stringify({sourceUrl:hn({coverUrl:e,monetBackgroundImage:t,tuning:r}),uploadedId:r.backgroundSource===`uploaded-global`?t?.id??null:null,theme:{backgroundColor:n.backgroundColor,primaryColor:n.primaryColor,accentColor:n.accentColor},tuning:{backgroundSource:r.backgroundSource,backgroundBlurPx:r.backgroundBlurPx,backgroundOverlayOpacity:r.backgroundOverlayOpacity,backgroundGrayscale:r.backgroundGrayscale,backgroundSaturation:r.backgroundSaturation,backgroundWash:r.backgroundWash,backgroundWashColorMode:r.backgroundWashColorMode,backgroundWashCustomColor:r.backgroundWashCustomColor,backgroundStreaksEnabled:r.backgroundStreaksEnabled}}),wn=null,Tn=()=>{if(wn!==null)return wn;if(typeof document>`u`)return!1;try{let e=document.createElement(`canvas`);e.width=2,e.height=2;let t=e.getContext(`2d`);return!t||typeof t.filter!=`string`?(wn=!1,!1):(t.fillStyle=`#000000`,t.fillRect(0,0,2,2),t.filter=`blur(1px)`,t.fillStyle=`#ffffff`,t.fillRect(0,0,1,1),wn=t.getImageData(1,1,1,1).data[0]>0,wn)}catch{return wn=!1,!1}},En=async({coverUrl:t,monetBackgroundImage:n,theme:r,tuning:i})=>{let a=hn({coverUrl:t,monetBackgroundImage:n,tuning:i});if(!a)return null;let o=await e(a),s;try{s=await gn(o?.url??a)}catch(e){throw o?.revoke(),e}o?.revoke();let c=document.createElement(`canvas`);c.width=cn,c.height=ln;let l=c.getContext(`2d`);return l?(l.fillStyle=r.backgroundColor,l.fillRect(0,0,c.width,c.height),l.save(),Tn()&&(l.filter=`blur(${K(i.backgroundBlurPx,0,60)}px)`),vn(l,s,c.width,c.height),l.restore(),xn(l,c.width,c.height,r,i),Sn(l,c.width,c.height,r,i),c.toDataURL(`image/jpeg`,.92)):null},Dn=e=>{let t=Cn(e),n=un.get(t);if(n)return n;let r=En(e).catch(()=>null);return un.set(t,r),r},On=240,kn=76,An=156,jn=3.4,Mn=.035,Nn=.01,Pn=12.9898,Fn=78.233,In=39.425,Ln=(e,t)=>(e%t+t)%t,Rn=(e,t)=>{let n=Math.sin(e*127.1+t*311.7)*43758.5453;return n-Math.floor(n)},zn=e=>e*e*(3-2*e),Bn=(e,t,n)=>{let r=Math.floor(e),i=Rn(Ln(r,t),n);return i+(Rn(Ln(r+1,t),n)-i)*zn(e-r)},Vn=(e,t)=>{let n=Bn(e,kn,t),r=Bn(e*2,152,t+17.31);return(n*.68+r*.32)*2-1},Hn=e=>{let t=e.reduce((e,t)=>Math.max(e,Math.abs(t)),0);return t>0?e.map(e=>e/t):e},Un=e=>{let t=Math.min(1,Math.max(0,e)),n=jn*t,r=1+n/100*2+Nn,i=Mn*t,a=[],o=[],s=[];for(let e=0;e<=An;e+=1){let t=kn*e/An;a.push(Vn(t,Pn)),o.push(Vn(t,Fn)),s.push(Vn(t,In))}let c=Hn(a),l=Hn(o),u=Hn(s);return{keyframes:c.map((e,t)=>({transform:`translate3d(${(e*n).toFixed(4)}%, ${(l[t]*n).toFixed(4)}%, 0) scale(${(r+i*((u[t]+1)/2)).toFixed(5)})`})),durationMs:On*1e3,maxTravelPercent:n,minScale:r}},Wn=180,Gn=(e,t,n)=>Math.min(n,Math.max(t,e)),Kn=(e,t,n,r,i)=>{let a=(0,N.useRef)(null),o=(0,N.useRef)(i);o.current=i,(0,N.useEffect)(()=>{let i=e.current;if(!i||!t||n<=0||typeof i.animate!=`function`||r)return;let s=Un(n),c=i.animate(s.keyframes,{duration:s.durationMs,iterations:1/0,easing:`linear`});return a.current=c,o.current&&c.pause(),()=>{c.cancel(),a.current=null}},[t,e,n,r]),(0,N.useEffect)(()=>{i?a.current?.pause():a.current?.play()},[i])},qn=(e,t,n)=>n.backgroundSource===`uploaded-global`?t?.url??e??null:e??t?.url??null,Jn=({coverUrl:e,monetBackgroundImage:t,theme:n,isDaylight:r=!1,tuning:i=M,transparentBackground:a=!1,staticMode:o=!1,paused:s=!1})=>{let[c,l]=(0,N.useState)(null),u=qn(e,t,i),d=(0,N.useMemo)(()=>`linear-gradient(135deg, ${A(n.accentColor,.22)}, ${A(n.backgroundColor,.96)} 50%, ${A(n.primaryColor,.18)})`,[n]),f=(0,N.useMemo)(()=>`linear-gradient(90deg, ${A(n.backgroundColor,.18)} 0%, ${A(n.backgroundColor,.32)} 34%, ${A(n.backgroundColor,.66)} 70%, ${A(n.backgroundColor,.82)} 100%)`,[n]),p=(0,N.useMemo)(()=>Cn({coverUrl:e,monetBackgroundImage:t,theme:n,tuning:i}),[e,t,n,i]);(0,N.useEffect)(()=>{let r=!1,o;return!u||a?(l(null),()=>{r=!0}):(o=window.setTimeout(()=>{Dn({coverUrl:e,monetBackgroundImage:t,theme:n,tuning:i}).then(e=>{r||l(t=>t===e?t:e)})},Wn),()=>{r=!0,o!==void 0&&window.clearTimeout(o)})},[p,u,a]);let m=(0,N.useRef)(null),h=Gn(i.backgroundDriftStrength??0,0,1),g=!!i.backgroundDriftEnabled&&!o&&h>0;Kn(m,g,h,ne(`monetBackground`),s);let _=(0,N.useMemo)(()=>g?{willChange:`transform`}:void 0,[g]),v=(0,N.useMemo)(()=>Tn(),[])?0:i.backgroundBlurPx,y=(0,N.useMemo)(()=>v<=0?{}:{filter:`blur(${v}px)`,WebkitFilter:`blur(${v}px)`,transform:`scale(1.1) translateZ(0)`},[v]);if(a)return null;let b=c?`url(${c})`:u?`linear-gradient(135deg, ${A(n.accentColor,.2)}, ${A(n.backgroundColor,.78)}), url(${u})`:d;if(i.backgroundLayout===`full-overlay`)return(0,P.jsxs)(`div`,{className:`absolute inset-0 z-0 overflow-hidden`,children:[(0,P.jsx)(`div`,{ref:m,className:`absolute inset-0`,style:_,children:(0,P.jsx)(te,{initial:!1,children:(0,P.jsx)(we.div,{initial:{opacity:0},animate:{opacity:1},exit:{opacity:0},transition:{duration:.8,ease:`easeInOut`},className:`absolute inset-0`,style:{backgroundColor:n.backgroundColor,backgroundImage:b,backgroundSize:`cover`,backgroundPosition:`center`,...y}},c||u||`fallback`)})}),(0,P.jsx)(`div`,{className:`absolute inset-0`,style:{background:f}})]});let x=(r?.7:.3)+Gn(i.backgroundOverlayOpacity,0,1)*.16,S=Gn(50+i.backgroundHalfPaneOffsetX,10,90);return(0,P.jsxs)(`div`,{className:`absolute inset-0 z-0 overflow-hidden`,children:[(0,P.jsx)(`div`,{className:`absolute inset-0`,style:{backgroundColor:n.backgroundColor,backgroundImage:d}}),(0,P.jsx)(te,{initial:!1,children:c||u?(0,P.jsx)(`div`,{className:`absolute inset-y-0 left-0 w-[72%] sm:w-[68%] lg:w-[60%] overflow-hidden`,style:{WebkitMaskImage:`linear-gradient(90deg, rgba(0,0,0,1) 0%, rgba(0,0,0,0.94) 48%, rgba(0,0,0,0.46) 74%, rgba(0,0,0,0) 100%)`,maskImage:`linear-gradient(90deg, rgba(0,0,0,1) 0%, rgba(0,0,0,0.94) 48%, rgba(0,0,0,0.46) 74%, rgba(0,0,0,0) 100%)`},children:(0,P.jsx)(`div`,{ref:m,className:`absolute inset-0`,style:_,children:(0,P.jsx)(we.div,{initial:{opacity:0},animate:{opacity:x},exit:{opacity:0},transition:{duration:.8,ease:`easeInOut`},className:`absolute inset-0`,style:{backgroundImage:b,backgroundRepeat:`no-repeat`,backgroundSize:`cover`,backgroundPosition:`${S}% center`,...y}},c||u||`fallback`)})}):null}),(0,P.jsx)(`div`,{className:`absolute inset-0`,style:{background:`linear-gradient(90deg, ${A(n.backgroundColor,.14)} 0%, ${A(n.backgroundColor,.28)} 28%, ${A(n.backgroundColor,.62)} 64%, ${A(n.backgroundColor,.86)} 100%)`}}),(0,P.jsx)(`div`,{className:`absolute inset-0`,style:{backgroundImage:`radial-gradient(circle at 18% 34%, ${A(n.accentColor,.18)}, transparent 36%)`,backgroundSize:`cover`,backgroundPosition:`center`}}),(0,P.jsx)(`div`,{className:`absolute inset-0`,style:{background:f}})]})},Yn=i({default:()=>Xn}),Xn=qe({mode:`monet`,order:20,labelKey:`options.visualizerBackgroundModeMonet`,labelFallback:`Monet`,render:({config:e,coverUrl:t,theme:n,isDaylight:r,staticMode:i,paused:a})=>(0,P.jsx)(Jn,{coverUrl:t,monetBackgroundImage:e?.customImage,theme:n,isDaylight:r,tuning:e?.monet?.tuning,transparentBackground:e?.transparent,staticMode:i,paused:a}),renderSettingsPanel:({config:e,actions:t,t:n,isDaylight:r,theme:i,controlCardBg:a,rangeInputClass:o,onSliderPointerDown:s,onSliderCommit:c})=>(0,P.jsx)(sn,{t:n,isDaylight:r,theme:i,controlCardBg:a,rangeInputClass:o,tuning:e?.monet?.tuning??M,onTuningChange:t?.monet?.onTuningChange,monetBackgroundImage:e?.customImage,onUploadMonetBackgroundImage:t?.customImage?.onUpload,onClearMonetBackgroundImage:t?.customImage?.onClear,isLoadingMonetBackgroundImage:t?.customImage?.isLoading,onSliderPointerDown:s,onSliderCommit:c}),renderQuickControls:({config:e,actions:t,t:n,isDaylight:r})=>{let i=(e?.monet?.tuning??M).backgroundLayout===`full-overlay`,a=n(i?`options.monetLayoutFullOverlay`:`options.monetLayoutHalfPane`);return(0,P.jsx)(Je,{isDaylight:r,label:a,title:`${n(`options.monetBackgroundLayout`)}: ${a}`,onClick:()=>t?.monet?.onTuningChange?.({backgroundLayout:i?`half-pane-gradient`:`full-overlay`})})},resetSettings:e=>e?.monet?.onResetTuning?.()}),Zn=1.8,Qn=.01,$n=16/9,er={fiberSize:.2,crumples:.35,crumpleSize:.35,folds:.65,foldCount:5,drops:.2,seed:5.8},tr={perspective:.4,count:20,focusCenter:.55,focusEdges:.8,swirl:.08,lensCircle:.1},nr=e=>Math.min(1,Math.max(0,e)),rr=e=>Math.min(Zn,Math.max(1,e)),ir=e=>e<=1?1:rr(e+Qn),ar=e=>ir(1/(1-2*Math.min(Math.max(e,0),.45))),or=(e,t,n)=>n&&!t?!e:e,sr=(e,t,n)=>or(!e,t,n),cr=(e,t)=>{let{folds:n,crumples:r,drops:i}=er;return ar(.02*(2*n+1.5*r+.2*i+.75*nr(e)+.1*nr(t)))},lr=(e,t)=>{let n=.5*Math.hypot($n,1),r=nr(t),i=.7*r**(1.3+2.7*r)*(1-tr.focusEdges),a=Math.max(.35,1-i/n);if(e<=0)return ir(1/a);let o=Math.min(e,1)*1.4,s=e=>{let t=2*n/e;return Math.tan(t*o)/Math.tan(o)/t},c=Math.max(1,2*n*o/1.45);if(c>=Zn||s(Zn)>Zn*a)return Zn;if(c===1&&s(1)<=a)return ir(1/a);let l=Zn;for(let e=0;e<32;e+=1){let e=(c+l)/2;s(e)>e*a?c=e:l=e}return ir(l)},ur=N.memo(({coverUrl:e,monetBackgroundImage:t,tuning:n,theme:r,isDaylight:i})=>{let a={...Oe,...n},o=a.imageSource===`uploaded-global`?t?.url??e:e??t?.url;return o?(0,P.jsxs)(`div`,{className:`absolute inset-0 z-0 overflow-hidden`,style:{backgroundColor:r.backgroundColor,pointerEvents:`none`},children:[(()=>{let e={width:`100%`,height:`100%`,image:o,fit:`cover`,minPixelRatio:1,maxPixelCount:2073600,style:{width:`100%`,height:`100%`}};switch(a.effect){case`fluted-glass`:return(0,P.jsx)(Mt,{...e,colorBack:r.backgroundColor,colorShadow:r.secondaryColor,colorHighlight:r.primaryColor,shadows:.25,size:a.flutedGlassSize,distortion:a.flutedGlassDistortion,blur:a.flutedGlassBlur,shape:`lines`,distortionShape:`prism`,highlights:.1,edges:.25},`${o}:fluted-glass`);case`paper-texture`:return(0,P.jsx)(jt,{...e,...er,colorFront:r.accentColor,colorBack:r.backgroundColor,contrast:a.paperTextureContrast,roughness:a.paperTextureRoughness,fiber:a.paperTextureFiber,scale:cr(a.paperTextureRoughness,a.paperTextureFiber)},`${o}:paper-texture`);case`halftone-dots`:return(0,P.jsx)(Ft,{...e,colorBack:r.backgroundColor,colorFront:r.accentColor,size:a.halftoneDotsSize,radius:a.halftoneDotsRadius,contrast:a.halftoneDotsContrast,originalColors:a.halftoneDotsOriginalColors,inverted:sr(a.halftoneDotsInverted,a.halftoneDotsOriginalColors,i),grid:`hex`,type:`gooey`,grainMixer:.12,grainOverlay:.06,grainSize:.5},`${o}:halftone-dots`);case`lens-distortion`:return(0,P.jsx)(Pt,{...e,...tr,spread:a.lensDistortionSpread,dispersion:a.lensDistortionDispersion,lensBulge:a.lensDistortionBulge,scale:lr(a.lensDistortionBulge,a.lensDistortionSpread)},`${o}:lens-distortion`);default:return(0,P.jsx)(Nt,{...e,colorBack:r.backgroundColor,colorFront:r.accentColor,colorHighlight:r.primaryColor,originalColors:a.originalColors,inverted:or(a.inverted,a.originalColors,i),type:a.ditheringType,size:a.size,colorSteps:a.colorSteps},`${o}:dithering`)}})(),a.overlayEnabled&&a.overlayOpacity>0&&(0,P.jsx)(`div`,{className:`absolute inset-0`,style:{backgroundColor:r.backgroundColor,opacity:a.overlayOpacity}})]}):(0,P.jsx)(`div`,{className:`absolute inset-0 z-0`,style:{backgroundColor:r.backgroundColor}})}),dr=e=>e.toFixed(2),fr=e=>`${Math.round(e*100)}%`,pr=(e,t)=>({borderColor:A(e.secondaryColor,t?.18:.16),selectedBg:A(e.accentColor,t?.1:.16)}),J=({label:e,value:t,min:n,max:r,step:i,rangeInputClass:a,theme:o,onChange:s,onPointerDown:c,onPointerUp:l,format:u=dr})=>(0,P.jsxs)(`label`,{className:`block space-y-2`,children:[(0,P.jsxs)(`span`,{className:`flex justify-between gap-3 text-sm`,style:{color:o.primaryColor},children:[(0,P.jsx)(`span`,{children:e}),(0,P.jsx)(`span`,{className:`font-mono opacity-70`,children:u(t)})]}),(0,P.jsx)(`input`,{type:`range`,min:n,max:r,step:i,value:t,onChange:e=>s(Number(e.target.value)),onPointerDown:c,onPointerUp:l,onPointerCancel:l,className:a})]}),mr=[`2x2`,`4x4`,`8x8`],hr=({t:e,isDaylight:t,theme:n,rangeInputClass:r,tuning:i,onTuningChange:a,onSliderPointerDown:o,onSliderCommit:s})=>{let{borderColor:c,selectedBg:l}=pr(n,t),u={rangeInputClass:r,theme:n,onPointerDown:o,onPointerUp:s};return(0,P.jsxs)(`div`,{className:`space-y-4 rounded-2xl border p-3`,style:{borderColor:c},children:[(0,P.jsx)(`div`,{className:`text-xs font-medium uppercase tracking-[0.2em]`,style:{color:n.secondaryColor},children:e(`options.nomandBackgroundEffectDithering`)}),(0,P.jsxs)(`div`,{className:`space-y-2`,children:[(0,P.jsx)(`div`,{className:`text-sm`,style:{color:n.primaryColor},children:e(`options.nomandBackgroundDitheringType`)}),(0,P.jsx)(`div`,{className:`grid grid-cols-3 gap-2`,children:mr.map(e=>(0,P.jsx)(`button`,{type:`button`,onClick:()=>a?.({ditheringType:e}),className:`rounded-xl border px-2 py-2 text-xs`,style:{borderColor:i.ditheringType===e?n.accentColor:c,backgroundColor:i.ditheringType===e?l:`transparent`,color:n.primaryColor},children:e},e))})]}),(0,P.jsx)(J,{...u,label:e(`options.nomandBackgroundSize`),value:i.size,min:.5,max:20,step:.5,format:e=>e.toFixed(1),onChange:e=>a?.({size:e})}),(0,P.jsx)(J,{...u,label:e(`options.nomandBackgroundColorSteps`),value:i.colorSteps,min:1,max:7,step:1,format:e=>String(Math.round(e)),onChange:e=>a?.({colorSteps:e})}),(0,P.jsx)(F,{label:e(`options.nomandBackgroundOriginalColors`),checked:i.originalColors,onChange:e=>a?.({originalColors:e}),theme:n}),(0,P.jsx)(F,{label:e(`options.nomandBackgroundInverted`),checked:i.inverted,onChange:e=>a?.({inverted:e}),theme:n})]})},gr=({t:e,isDaylight:t,theme:n,rangeInputClass:r,tuning:i,onTuningChange:a,onSliderPointerDown:o,onSliderCommit:s})=>{let{borderColor:c}=pr(n,t),l={rangeInputClass:r,theme:n,onPointerDown:o,onPointerUp:s};return(0,P.jsxs)(`div`,{className:`space-y-4 rounded-2xl border p-3`,style:{borderColor:c},children:[(0,P.jsx)(`div`,{className:`text-xs font-medium uppercase tracking-[0.2em]`,style:{color:n.secondaryColor},children:e(`options.nomandBackgroundEffectFlutedGlass`)}),(0,P.jsx)(J,{...l,label:e(`options.nomandBackgroundFlutedGlassSize`),value:i.flutedGlassSize,min:.1,max:1,step:.05,onChange:e=>a?.({flutedGlassSize:e})}),(0,P.jsx)(J,{...l,label:e(`options.nomandBackgroundFlutedGlassDistortion`),value:i.flutedGlassDistortion,min:0,max:1,step:.05,format:fr,onChange:e=>a?.({flutedGlassDistortion:e})}),(0,P.jsx)(J,{...l,label:e(`options.nomandBackgroundFlutedGlassBlur`),value:i.flutedGlassBlur,min:0,max:1,step:.05,format:fr,onChange:e=>a?.({flutedGlassBlur:e})})]})},_r=({t:e,isDaylight:t,theme:n,rangeInputClass:r,tuning:i,onTuningChange:a,onSliderPointerDown:o,onSliderCommit:s})=>{let{borderColor:c}=pr(n,t),l={rangeInputClass:r,theme:n,onPointerDown:o,onPointerUp:s};return(0,P.jsxs)(`div`,{className:`space-y-4 rounded-2xl border p-3`,style:{borderColor:c},children:[(0,P.jsx)(`div`,{className:`text-xs font-medium uppercase tracking-[0.2em]`,style:{color:n.secondaryColor},children:e(`options.nomandBackgroundEffectHalftoneDots`)}),(0,P.jsx)(J,{...l,label:e(`options.nomandBackgroundHalftoneDotsSize`),value:i.halftoneDotsSize,min:.1,max:1,step:.05,onChange:e=>a?.({halftoneDotsSize:e})}),(0,P.jsx)(J,{...l,label:e(`options.nomandBackgroundHalftoneDotsRadius`),value:i.halftoneDotsRadius,min:.1,max:2,step:.05,onChange:e=>a?.({halftoneDotsRadius:e})}),(0,P.jsx)(J,{...l,label:e(`options.nomandBackgroundHalftoneDotsContrast`),value:i.halftoneDotsContrast,min:0,max:1,step:.05,format:fr,onChange:e=>a?.({halftoneDotsContrast:e})}),(0,P.jsx)(F,{label:e(`options.nomandBackgroundOriginalColors`),checked:i.halftoneDotsOriginalColors,onChange:e=>a?.({halftoneDotsOriginalColors:e}),theme:n}),(0,P.jsx)(F,{label:e(`options.nomandBackgroundInverted`),checked:i.halftoneDotsInverted,onChange:e=>a?.({halftoneDotsInverted:e}),theme:n})]})},vr=({t:e,isDaylight:t,theme:n,rangeInputClass:r,tuning:i,onTuningChange:a,onSliderPointerDown:o,onSliderCommit:s})=>{let{borderColor:c}=pr(n,t),l={rangeInputClass:r,theme:n,onPointerDown:o,onPointerUp:s};return(0,P.jsxs)(`div`,{className:`space-y-4 rounded-2xl border p-3`,style:{borderColor:c},children:[(0,P.jsx)(`div`,{className:`text-xs font-medium uppercase tracking-[0.2em]`,style:{color:n.secondaryColor},children:e(`options.nomandBackgroundEffectLensDistortion`)}),(0,P.jsx)(J,{...l,label:e(`options.nomandBackgroundLensDistortionSpread`),value:i.lensDistortionSpread,min:0,max:1,step:.05,format:fr,onChange:e=>a?.({lensDistortionSpread:e})}),(0,P.jsx)(J,{...l,label:e(`options.nomandBackgroundLensDistortionBulge`),value:i.lensDistortionBulge,min:-1,max:1,step:.05,onChange:e=>a?.({lensDistortionBulge:e})}),(0,P.jsx)(J,{...l,label:e(`options.nomandBackgroundLensDistortionDispersion`),value:i.lensDistortionDispersion,min:0,max:1,step:.05,format:fr,onChange:e=>a?.({lensDistortionDispersion:e})})]})},yr=({t:e,isDaylight:t,theme:n,rangeInputClass:r,tuning:i,onTuningChange:a,onSliderPointerDown:o,onSliderCommit:s})=>{let{borderColor:c}=pr(n,t),l={rangeInputClass:r,theme:n,onPointerDown:o,onPointerUp:s};return(0,P.jsxs)(`div`,{className:`space-y-4 rounded-2xl border p-3`,style:{borderColor:c},children:[(0,P.jsx)(`div`,{className:`text-xs font-medium uppercase tracking-[0.2em]`,style:{color:n.secondaryColor},children:e(`options.nomandBackgroundEffectPaperTexture`)}),(0,P.jsx)(J,{...l,label:e(`options.nomandBackgroundPaperTextureContrast`),value:i.paperTextureContrast,min:0,max:1,step:.05,format:fr,onChange:e=>a?.({paperTextureContrast:e})}),(0,P.jsx)(J,{...l,label:e(`options.nomandBackgroundPaperTextureRoughness`),value:i.paperTextureRoughness,min:0,max:1,step:.05,format:fr,onChange:e=>a?.({paperTextureRoughness:e})}),(0,P.jsx)(J,{...l,label:e(`options.nomandBackgroundPaperTextureFiber`),value:i.paperTextureFiber,min:0,max:1,step:.05,format:fr,onChange:e=>a?.({paperTextureFiber:e})})]})},br=[`dithering`,`fluted-glass`,`paper-texture`,`halftone-dots`,`lens-distortion`],xr={dithering:`options.nomandBackgroundEffectDithering`,"fluted-glass":`options.nomandBackgroundEffectFlutedGlass`,"paper-texture":`options.nomandBackgroundEffectPaperTexture`,"halftone-dots":`options.nomandBackgroundEffectHalftoneDots`,"lens-distortion":`options.nomandBackgroundEffectLensDistortion`},Sr=e=>{let{t,isDaylight:n,theme:r,tuning:i}=e,{borderColor:a,selectedBg:o}=pr(r,n);return(0,P.jsxs)(`div`,{className:`space-y-4`,children:[(0,P.jsxs)(`div`,{className:`space-y-2`,children:[(0,P.jsx)(`div`,{className:`text-sm`,style:{color:r.primaryColor},children:t(`options.nomandBackgroundEffect`)}),(0,P.jsx)(`div`,{className:`grid grid-cols-2 gap-2 sm:grid-cols-3`,children:br.map(n=>(0,P.jsx)(`button`,{type:`button`,onClick:()=>e.onTuningChange?.({effect:n}),className:`rounded-xl border px-2 py-2 text-xs`,style:{borderColor:i.effect===n?r.accentColor:a,backgroundColor:i.effect===n?o:`transparent`,color:r.primaryColor},children:t(xr[n])},n))})]}),i.effect===`dithering`&&(0,P.jsx)(hr,{...e}),i.effect===`fluted-glass`&&(0,P.jsx)(gr,{...e}),i.effect===`paper-texture`&&(0,P.jsx)(yr,{...e}),i.effect===`halftone-dots`&&(0,P.jsx)(_r,{...e}),i.effect===`lens-distortion`&&(0,P.jsx)(vr,{...e})]})},Cr=({t:e,isDaylight:t,theme:n,controlCardBg:r,rangeInputClass:i,tuning:a,onTuningChange:s,monetBackgroundImage:l,onUploadMonetBackgroundImage:u,onClearMonetBackgroundImage:d,isLoadingMonetBackgroundImage:f=!1,onSliderPointerDown:p,onSliderCommit:m})=>{let h={...Oe,...a},g=(0,N.useRef)(null),[_,v]=(0,N.useState)(``),y=A(n.secondaryColor,t?.18:.16),b=A(n.accentColor,t?.1:.16),x=e=>{s?.({imageSource:e})},S=async t=>{if(!t.length||!u)return;let n=await u(t);v(n.ok?e(`options.nomandBackgroundUploadSuccess`):n.error??e(`options.nomandBackgroundUploadFailed`)),n.ok&&x(`uploaded-global`)};return(0,P.jsxs)(`div`,{className:`rounded-[24px] border p-4 space-y-4`,style:{backgroundColor:r,borderColor:y},children:[(0,P.jsxs)(`div`,{className:`space-y-1`,children:[(0,P.jsx)(`div`,{className:`text-sm font-medium`,style:{color:n.primaryColor},children:e(`options.nomandBackgroundSettings`)}),(0,P.jsx)(`div`,{className:`text-xs opacity-70`,style:{color:n.secondaryColor},children:e(`options.nomandBackgroundSettingsDesc`)})]}),(0,P.jsxs)(`div`,{className:`space-y-2`,children:[(0,P.jsx)(`div`,{className:`text-sm`,style:{color:n.primaryColor},children:e(`options.nomandBackgroundSource`)}),(0,P.jsx)(`div`,{className:`grid grid-cols-2 gap-2`,children:[[`cover-derived`,e(`options.monetBackgroundSourceCover`)],[`uploaded-global`,e(`options.monetBackgroundSourceUploaded`)]].map(([e,t])=>(0,P.jsx)(`button`,{type:`button`,disabled:e===`uploaded-global`&&!l&&!f,onClick:()=>x(e),className:`rounded-2xl border px-3 py-2 text-sm disabled:opacity-40`,style:{borderColor:h.imageSource===e?n.accentColor:y,backgroundColor:h.imageSource===e?b:`transparent`,color:n.primaryColor},children:t},e))}),(0,P.jsxs)(`div`,{className:`flex flex-wrap gap-2`,children:[(0,P.jsx)(`input`,{ref:g,type:`file`,accept:`image/png,image/jpeg,image/webp,image/gif`,className:`hidden`,onChange:e=>{S(Array.from(e.target.files??[])),e.target.value=``}}),(0,P.jsxs)(`button`,{type:`button`,disabled:f||!u,onClick:()=>g.current?.click(),className:`inline-flex items-center gap-2 rounded-full border px-3 py-2 text-xs disabled:opacity-40`,style:{borderColor:y,color:n.primaryColor},children:[(0,P.jsx)(o,{size:14}),e(`options.monetUploadBackground`)]}),(0,P.jsxs)(`button`,{type:`button`,disabled:!l||!d,onClick:()=>void d?.(),className:`inline-flex items-center gap-2 rounded-full border px-3 py-2 text-xs disabled:opacity-40`,style:{borderColor:y,color:n.secondaryColor},children:[(0,P.jsx)(c,{size:14}),e(`options.monetClearBackground`)]})]}),(0,P.jsx)(`div`,{className:`truncate text-xs opacity-60`,style:{color:n.secondaryColor},children:_||l?.name||`-`})]}),(0,P.jsx)(Sr,{t:e,isDaylight:t,theme:n,rangeInputClass:i,tuning:h,onTuningChange:s,onSliderPointerDown:p,onSliderCommit:m}),(0,P.jsxs)(`div`,{className:`space-y-3 rounded-2xl border p-3`,style:{borderColor:y},children:[(0,P.jsx)(F,{label:e(`options.nomandBackgroundOverlay`),description:e(`options.nomandBackgroundOverlayDesc`),checked:h.overlayEnabled,onChange:e=>s?.({overlayEnabled:e}),theme:n}),(0,P.jsxs)(`label`,{className:`block space-y-2 ${h.overlayEnabled?``:`opacity-45`}`,children:[(0,P.jsxs)(`span`,{className:`flex justify-between text-sm`,style:{color:n.primaryColor},children:[(0,P.jsx)(`span`,{children:e(`options.nomandBackgroundOverlayOpacity`)}),(0,P.jsxs)(`span`,{className:`font-mono opacity-70`,children:[Math.round(h.overlayOpacity*100),`%`]})]}),(0,P.jsx)(`input`,{type:`range`,min:`0`,max:`1`,step:`0.05`,value:h.overlayOpacity,disabled:!h.overlayEnabled,onChange:e=>s?.({overlayOpacity:Number(e.target.value)}),onPointerDown:p,onPointerUp:m,className:i})]})]})]})},wr=i({default:()=>Tr}),Tr=qe({mode:`nomand`,order:30,labelKey:`options.visualizerBackgroundModeNomand`,labelFallback:`Nomand`,render:({config:e,coverUrl:t,theme:n,isDaylight:r})=>(0,P.jsx)(ur,{coverUrl:t,monetBackgroundImage:e?.customImage,tuning:e?.nomand?.tuning,theme:n,isDaylight:r}),renderSettingsPanel:({config:e,actions:t,...n})=>(0,P.jsx)(Cr,{...n,tuning:e?.nomand?.tuning??Oe,onTuningChange:t?.nomand?.onTuningChange,monetBackgroundImage:e?.customImage,onUploadMonetBackgroundImage:t?.customImage?.onUpload,onClearMonetBackgroundImage:t?.customImage?.onClear,isLoadingMonetBackgroundImage:t?.customImage?.isLoading}),renderQuickControls:({config:e,actions:t,t:n,theme:r})=>{let i=e?.nomand?.tuning??Oe;return(0,P.jsx)(Ye,{active:i.overlayEnabled,theme:r,label:n(`options.nomandBackgroundOverlay`),onToggle:()=>t?.nomand?.onTuningChange?.({overlayEnabled:!i.overlayEnabled}),children:(0,P.jsx)(l,{size:14})})},resetSettings:e=>e?.nomand?.onResetTuning?.()}),Er=5120,Dr=5121,Or=5122,kr=5123,Ar=5124,jr=5125,Mr=5126,Nr=32819,Pr=32820,Fr=33635,Ir=5131,Lr=33640,Rr=35899,zr=35902,Br=36269,Vr=34042,Hr={};{let e=Hr;e[Er]=Int8Array,e[Dr]=Uint8Array,e[Or]=Int16Array,e[kr]=Uint16Array,e[Ar]=Int32Array,e[jr]=Uint32Array,e[Mr]=Float32Array,e[Nr]=Uint16Array,e[Pr]=Uint16Array,e[Fr]=Uint16Array,e[Ir]=Uint16Array,e[Lr]=Uint32Array,e[Rr]=Uint32Array,e[zr]=Uint32Array,e[Br]=Uint32Array,e[Vr]=Uint32Array}function Ur(e){if(e instanceof Int8Array)return Er;if(e instanceof Uint8Array||e instanceof Uint8ClampedArray)return Dr;if(e instanceof Int16Array)return Or;if(e instanceof Uint16Array)return kr;if(e instanceof Int32Array)return Ar;if(e instanceof Uint32Array)return jr;if(e instanceof Float32Array)return Mr;throw Error(`unsupported typed array type`)}function Wr(e){if(e===Int8Array)return Er;if(e===Uint8Array||e===Uint8ClampedArray)return Dr;if(e===Int16Array)return Or;if(e===Uint16Array)return kr;if(e===Int32Array)return Ar;if(e===Uint32Array)return jr;if(e===Float32Array)return Mr;throw Error(`unsupported typed array type`)}function Gr(e){let t=Hr[e];if(!t)throw Error(`unknown gl type`);return t}var Kr=typeof SharedArrayBuffer<`u`?function(e){return e&&e.buffer&&(e.buffer instanceof ArrayBuffer||e.buffer instanceof SharedArrayBuffer)}:function(e){return e&&e.buffer&&e.buffer instanceof ArrayBuffer};function qr(...e){console.error(...e)}function Jr(...e){console.warn(...e)}var Yr=new Map;function Xr(e,t){if(!e||typeof e!=`object`)return!1;let n=Yr.get(t);n||(n=new WeakMap,Yr.set(t,n));let r=n.get(e);if(r===void 0){let i=Object.prototype.toString.call(e);r=i.substring(8,i.length-1)===t,n.set(e,r)}return r}function Zr(e,t){return typeof WebGLBuffer<`u`&&Xr(t,`WebGLBuffer`)}function Qr(e,t){return typeof WebGLTexture<`u`&&Xr(t,`WebGLTexture`)}var $r=35044,ei=34962,ti=34963,ni=34660,ri=5120,ii=5121,ai=5122,oi=5123,si=5124,ci=5125,li=5126,ui={attribPrefix:``};function di(e,t,n,r,i){e.bindBuffer(t,n),e.bufferData(t,r,i||$r)}function fi(e,t,n,r){if(Zr(e,t))return t;n||=ei;let i=e.createBuffer();return di(e,n,i,t,r),i}function pi(e){return e===`indices`}function mi(e){return e===Int8Array||e===Uint8Array}function hi(e){return e.length?e:e.data}var gi=/coord|texture/i,_i=/color|colour/i;function vi(e,t){let n;if(n=gi.test(e)?2:_i.test(e)?4:3,t%n>0)throw Error(`Can not guess numComponents for attribute '${e}'. Tried ${n} but ${t} values is not evenly divisible by ${n}. You should specify it.`);return n}function yi(e,t,n){return e.numComponents||e.size||vi(t,n||hi(e).length)}function bi(e,t){if(Kr(e))return e;if(Kr(e.data))return e.data;Array.isArray(e)&&(e={data:e});let n=e.type?Si(e.type):void 0;return n||=pi(t)?Uint16Array:Float32Array,new n(e.data)}function xi(e){return typeof e==`number`?e:e?Wr(e):li}function Si(e){return typeof e==`number`?Gr(e):e||Float32Array}function Ci(e,t){return{buffer:t.buffer,numValues:24,type:xi(t.type),arrayType:Si(t.type)}}function wi(e,t){let n=t.data||t,r=Si(t.type),i=n*r.BYTES_PER_ELEMENT,a=e.createBuffer();return e.bindBuffer(ei,a),e.bufferData(ei,i,t.drawType||$r),{buffer:a,numValues:n,type:Wr(r),arrayType:r}}function Ti(e,t,n){let r=bi(t,n);return{arrayType:r.constructor,buffer:fi(e,r,void 0,t.drawType),type:Ur(r),numValues:0}}function Ei(e,t){let n={};return Object.keys(t).forEach(function(r){if(!pi(r)){let i=t[r],a=i.attrib||i.name||i.attribName||ui.attribPrefix+r;if(i.value){if(!Array.isArray(i.value)&&!Kr(i.value))throw Error(`array.value is not array or typedarray`);n[a]={value:i.value}}else{let t;t=i.buffer&&i.buffer instanceof WebGLBuffer?Ci:typeof i==`number`||typeof i.data==`number`?wi:Ti;let{buffer:o,type:s,numValues:c,arrayType:l}=t(e,i,r),u=i.normalize===void 0?mi(l):i.normalize,d=yi(i,r,c);n[a]={buffer:o,numComponents:d,type:s,normalize:u,stride:i.stride||0,offset:i.offset||0,divisor:i.divisor===void 0?void 0:i.divisor,drawType:i.drawType}}}}),e.bindBuffer(ei,null),n}function Di(e,t){return t===ri||t===ii?1:t===ai||t===oi?2:t===si||t===ci||t===li?4:0}var Oi=[`position`,`positions`,`a_position`];function ki(e,t){let n,r=0;for(;r<Oi.length&&(n=Oi[r],!(n in t||(n=ui.attribPrefix+n,n in t)));++r);r===Oi.length&&(n=Object.keys(t)[0]);let i=t[n];if(!i.buffer)return 1;e.bindBuffer(ei,i.buffer);let a=e.getBufferParameter(ei,ni);e.bindBuffer(ei,null);let o=a/Di(e,i.type),s=i.numComponents||i.size,c=o/s;if(c%1!=0)throw Error(`numComponents ${s} not correct for length ${length}`);return c}function Ai(e,t,n){let r=Ei(e,t),i=Object.assign({},n||{});i.attribs=Object.assign({},n?n.attribs:{},r);let a=t.indices;if(a){let t=bi(a,`indices`);i.indices=fi(e,t,ti),i.numElements=t.length,i.elementType=Ur(t)}else i.numElements||=ki(e,i.attribs);return i}function ji(e){return!!e.texStorage2D}var Mi=function(){let e={},t={};function n(n){let r=n.constructor.name;if(!e[r]){for(let e in n)if(typeof n[e]==`number`){let r=t[n[e]];t[n[e]]=r?`${r} | ${e}`:e}e[r]=!0}}return function(e,r){return n(e),t[r]||(typeof r==`number`?`0x${r.toString(16)}`:r)}}();new Uint8Array([128,192,255,255]);var Ni=6406,Pi=6407,Fi=6408,Ii=6409,Li=6410,Ri=6402,zi=34041,Bi=33319,Vi=33320,Hi=6403,Ui=36244,Wi=36248,Gi=36249,Ki={};{let e=Ki;e[Ni]={numColorComponents:1},e[Ii]={numColorComponents:1},e[Li]={numColorComponents:2},e[Pi]={numColorComponents:3},e[Fi]={numColorComponents:4},e[Hi]={numColorComponents:1},e[Ui]={numColorComponents:1},e[Bi]={numColorComponents:2},e[Vi]={numColorComponents:2},e[Pi]={numColorComponents:3},e[Wi]={numColorComponents:3},e[Fi]={numColorComponents:4},e[Gi]={numColorComponents:4},e[Ri]={numColorComponents:1},e[zi]={numColorComponents:2}}var qi=qr;function Ji(e){return typeof document<`u`&&document.getElementById?document.getElementById(e):null}var Yi=33984,Xi=34962,Zi=34963,Qi=35713,$i=35714,ea=35632,ta=35633,na=35981,ra=35718,ia=35721,aa=35971,oa=35382,sa=35396,ca=35398,la=35392,ua=35395,da=5126,fa=35664,pa=35665,ma=35666,ha=5124,ga=35667,_a=35668,va=35669,ya=35670,ba=35671,xa=35672,Sa=35673,Ca=35674,wa=35675,Ta=35676,Ea=35678,Da=35680,Oa=35679,ka=35682,Aa=35685,ja=35686,Ma=35687,Na=35688,Pa=35689,Fa=35690,Ia=36289,La=36292,Ra=36293,za=5125,Ba=36294,Va=36295,Ha=36296,Ua=36298,Wa=36299,Ga=36300,Ka=36303,qa=36306,Ja=36307,Ya=36308,Xa=36311,Za=3553,Qa=34067,$a=32879,eo=35866,Y={};function to(e,t){return Y[t].bindPoint}function no(e,t){return function(n){e.uniform1f(t,n)}}function ro(e,t){return function(n){e.uniform1fv(t,n)}}function io(e,t){return function(n){e.uniform2fv(t,n)}}function ao(e,t){return function(n){e.uniform3fv(t,n)}}function oo(e,t){return function(n){e.uniform4fv(t,n)}}function so(e,t){return function(n){e.uniform1i(t,n)}}function co(e,t){return function(n){e.uniform1iv(t,n)}}function lo(e,t){return function(n){e.uniform2iv(t,n)}}function uo(e,t){return function(n){e.uniform3iv(t,n)}}function fo(e,t){return function(n){e.uniform4iv(t,n)}}function po(e,t){return function(n){e.uniform1ui(t,n)}}function mo(e,t){return function(n){e.uniform1uiv(t,n)}}function ho(e,t){return function(n){e.uniform2uiv(t,n)}}function go(e,t){return function(n){e.uniform3uiv(t,n)}}function _o(e,t){return function(n){e.uniform4uiv(t,n)}}function vo(e,t){return function(n){e.uniformMatrix2fv(t,!1,n)}}function yo(e,t){return function(n){e.uniformMatrix3fv(t,!1,n)}}function bo(e,t){return function(n){e.uniformMatrix4fv(t,!1,n)}}function xo(e,t){return function(n){e.uniformMatrix2x3fv(t,!1,n)}}function So(e,t){return function(n){e.uniformMatrix3x2fv(t,!1,n)}}function Co(e,t){return function(n){e.uniformMatrix2x4fv(t,!1,n)}}function wo(e,t){return function(n){e.uniformMatrix4x2fv(t,!1,n)}}function To(e,t){return function(n){e.uniformMatrix3x4fv(t,!1,n)}}function Eo(e,t){return function(n){e.uniformMatrix4x3fv(t,!1,n)}}function X(e,t,n,r){let i=to(e,t);return ji(e)?function(t){let a,o;!t||Qr(e,t)?(a=t,o=null):(a=t.texture,o=t.sampler),e.uniform1i(r,n),e.activeTexture(Yi+n),e.bindTexture(i,a),e.bindSampler(n,o)}:function(t){e.uniform1i(r,n),e.activeTexture(Yi+n),e.bindTexture(i,t)}}function Z(e,t,n,r,i){let a=to(e,t),o=new Int32Array(i);for(let e=0;e<i;++e)o[e]=n+e;return ji(e)?function(t){e.uniform1iv(r,o),t.forEach(function(t,r){e.activeTexture(Yi+o[r]);let i,s;!t||Qr(e,t)?(i=t,s=null):(i=t.texture,s=t.sampler),e.bindSampler(n,s),e.bindTexture(a,i)})}:function(t){e.uniform1iv(r,o),t.forEach(function(t,n){e.activeTexture(Yi+o[n]),e.bindTexture(a,t)})}}Y[da]={Type:Float32Array,size:4,setter:no,arraySetter:ro},Y[fa]={Type:Float32Array,size:8,setter:io,cols:2},Y[pa]={Type:Float32Array,size:12,setter:ao,cols:3},Y[ma]={Type:Float32Array,size:16,setter:oo,cols:4},Y[ha]={Type:Int32Array,size:4,setter:so,arraySetter:co},Y[ga]={Type:Int32Array,size:8,setter:lo,cols:2},Y[_a]={Type:Int32Array,size:12,setter:uo,cols:3},Y[va]={Type:Int32Array,size:16,setter:fo,cols:4},Y[za]={Type:Uint32Array,size:4,setter:po,arraySetter:mo},Y[Ba]={Type:Uint32Array,size:8,setter:ho,cols:2},Y[Va]={Type:Uint32Array,size:12,setter:go,cols:3},Y[Ha]={Type:Uint32Array,size:16,setter:_o,cols:4},Y[ya]={Type:Uint32Array,size:4,setter:so,arraySetter:co},Y[ba]={Type:Uint32Array,size:8,setter:lo,cols:2},Y[xa]={Type:Uint32Array,size:12,setter:uo,cols:3},Y[Sa]={Type:Uint32Array,size:16,setter:fo,cols:4},Y[Ca]={Type:Float32Array,size:32,setter:vo,rows:2,cols:2},Y[wa]={Type:Float32Array,size:48,setter:yo,rows:3,cols:3},Y[Ta]={Type:Float32Array,size:64,setter:bo,rows:4,cols:4},Y[Aa]={Type:Float32Array,size:32,setter:xo,rows:2,cols:3},Y[ja]={Type:Float32Array,size:32,setter:Co,rows:2,cols:4},Y[Ma]={Type:Float32Array,size:48,setter:So,rows:3,cols:2},Y[Na]={Type:Float32Array,size:48,setter:To,rows:3,cols:4},Y[Pa]={Type:Float32Array,size:64,setter:wo,rows:4,cols:2},Y[Fa]={Type:Float32Array,size:64,setter:Eo,rows:4,cols:3},Y[Ea]={Type:null,size:0,setter:X,arraySetter:Z,bindPoint:Za},Y[Da]={Type:null,size:0,setter:X,arraySetter:Z,bindPoint:Qa},Y[Oa]={Type:null,size:0,setter:X,arraySetter:Z,bindPoint:$a},Y[ka]={Type:null,size:0,setter:X,arraySetter:Z,bindPoint:Za},Y[Ia]={Type:null,size:0,setter:X,arraySetter:Z,bindPoint:eo},Y[La]={Type:null,size:0,setter:X,arraySetter:Z,bindPoint:eo},Y[Ra]={Type:null,size:0,setter:X,arraySetter:Z,bindPoint:Qa},Y[Ua]={Type:null,size:0,setter:X,arraySetter:Z,bindPoint:Za},Y[Wa]={Type:null,size:0,setter:X,arraySetter:Z,bindPoint:$a},Y[Ga]={Type:null,size:0,setter:X,arraySetter:Z,bindPoint:Qa},Y[Ka]={Type:null,size:0,setter:X,arraySetter:Z,bindPoint:eo},Y[qa]={Type:null,size:0,setter:X,arraySetter:Z,bindPoint:Za},Y[Ja]={Type:null,size:0,setter:X,arraySetter:Z,bindPoint:$a},Y[Ya]={Type:null,size:0,setter:X,arraySetter:Z,bindPoint:Qa},Y[Xa]={Type:null,size:0,setter:X,arraySetter:Z,bindPoint:eo};function Do(e,t){return function(n){if(n.value)switch(e.disableVertexAttribArray(t),n.value.length){case 4:e.vertexAttrib4fv(t,n.value);break;case 3:e.vertexAttrib3fv(t,n.value);break;case 2:e.vertexAttrib2fv(t,n.value);break;case 1:e.vertexAttrib1fv(t,n.value);break;default:throw Error(`the length of a float constant value must be between 1 and 4!`)}else e.bindBuffer(Xi,n.buffer),e.enableVertexAttribArray(t),e.vertexAttribPointer(t,n.numComponents||n.size,n.type||da,n.normalize||!1,n.stride||0,n.offset||0),e.vertexAttribDivisor&&e.vertexAttribDivisor(t,n.divisor||0)}}function Oo(e,t){return function(n){if(n.value){if(e.disableVertexAttribArray(t),n.value.length===4)e.vertexAttrib4iv(t,n.value);else throw Error(`The length of an integer constant value must be 4!`)}else e.bindBuffer(Xi,n.buffer),e.enableVertexAttribArray(t),e.vertexAttribIPointer(t,n.numComponents||n.size,n.type||ha,n.stride||0,n.offset||0),e.vertexAttribDivisor&&e.vertexAttribDivisor(t,n.divisor||0)}}function ko(e,t){return function(n){if(n.value){if(e.disableVertexAttribArray(t),n.value.length===4)e.vertexAttrib4uiv(t,n.value);else throw Error(`The length of an unsigned integer constant value must be 4!`)}else e.bindBuffer(Xi,n.buffer),e.enableVertexAttribArray(t),e.vertexAttribIPointer(t,n.numComponents||n.size,n.type||za,n.stride||0,n.offset||0),e.vertexAttribDivisor&&e.vertexAttribDivisor(t,n.divisor||0)}}function Ao(e,t,n){let r=n.size,i=n.count;return function(n){e.bindBuffer(Xi,n.buffer);let a=n.size||n.numComponents||r,o=a/i,s=n.type||da,c=Y[s].size*a,l=n.normalize||!1,u=n.offset||0,d=c/i;for(let r=0;r<i;++r)e.enableVertexAttribArray(t+r),e.vertexAttribPointer(t+r,o,s,l,c,u+d*r),e.vertexAttribDivisor&&e.vertexAttribDivisor(t+r,n.divisor||0)}}var Q={};Q[da]={size:4,setter:Do},Q[fa]={size:8,setter:Do},Q[pa]={size:12,setter:Do},Q[ma]={size:16,setter:Do},Q[ha]={size:4,setter:Oo},Q[ga]={size:8,setter:Oo},Q[_a]={size:12,setter:Oo},Q[va]={size:16,setter:Oo},Q[za]={size:4,setter:ko},Q[Ba]={size:8,setter:ko},Q[Va]={size:12,setter:ko},Q[Ha]={size:16,setter:ko},Q[ya]={size:4,setter:Oo},Q[ba]={size:8,setter:Oo},Q[xa]={size:12,setter:Oo},Q[Sa]={size:16,setter:Oo},Q[Ca]={size:4,setter:Ao,count:2},Q[wa]={size:9,setter:Ao,count:3},Q[Ta]={size:16,setter:Ao,count:4};var jo=/ERROR:\s*\d+:(\d+)/gi;function Mo(e,t=``,n=0){let r=[...t.matchAll(jo)],i=new Map(r.map((e,n)=>{let i=parseInt(e[1]),a=r[n+1],o=a?a.index:t.length,s=t.substring(e.index,o);return[i-1,s]}));return e.split(`
`).map((e,t)=>{let r=i.get(t);return`${t+1+n}: ${e}${r?`\n\n^^^ ${r}`:``}`}).join(`
`)}var No=/^[ \t]*\n/;function Po(e){let t=0;return No.test(e)&&(t=1,e=e.replace(No,``)),{lineOffset:t,shaderSource:e}}function Fo(e,t){return e.errorCallback(t),e.callback&&setTimeout(()=>{e.callback(`${t}\n${e.errors.join(`
`)}`)}),null}function Io(e,t,n,r){if(r||=qi,!e.getShaderParameter(n,Qi)){let i=e.getShaderInfoLog(n),{lineOffset:a,shaderSource:o}=Po(e.getShaderSource(n)),s=`${Mo(o,i,a)}\nError compiling ${Mi(e,t)}: ${i}`;return r(s),s}return``}function Lo(e,t,n){let r,i,a;if(typeof t==`function`&&(n=t,t=void 0),typeof e==`function`)n=e,e=void 0;else if(e&&!Array.isArray(e)){let t=e;n=t.errorCallback,e=t.attribLocations,r=t.transformFeedbackVaryings,i=t.transformFeedbackMode,a=t.callback}let o=n||qi,s=[],c={errorCallback(e,...t){s.push(e),o(e,...t)},transformFeedbackVaryings:r,transformFeedbackMode:i,callback:a,errors:s};{let n={};Array.isArray(e)?e.forEach(function(e,r){n[e]=t?t[r]:r}):n=e||{},c.attribLocations=n}return c}var Ro=[`VERTEX_SHADER`,`FRAGMENT_SHADER`];function zo(e,t){if(t.indexOf(`frag`)>=0)return ea;if(t.indexOf(`vert`)>=0)return ta}function Bo(e,t,n){let r=e.getAttachedShaders(t);for(let t of r)n.has(t)||e.deleteShader(t);e.deleteProgram(t)}var Vo=(e=0)=>new Promise(t=>setTimeout(t,e));function Ho(e,t,n){let r=e.createProgram(),{attribLocations:i,transformFeedbackVaryings:a,transformFeedbackMode:o}=Lo(n);for(let n=0;n<t.length;++n){let i=t[n];if(typeof i==`string`){let t=Ji(i),r=t?t.text:i,a=e[Ro[n]];t&&t.type&&(a=zo(e,t.type)||a),i=e.createShader(a),e.shaderSource(i,Po(r).shaderSource),e.compileShader(i)}e.attachShader(r,i)}Object.entries(i).forEach(([t,n])=>e.bindAttribLocation(r,n,t));{let t=a;t&&(t.attribs&&(t=t.attribs),Array.isArray(t)||(t=Object.keys(t)),e.transformFeedbackVaryings(r,t,o||na))}return e.linkProgram(r),r}function Uo(e,t,n,r,i){let a=Lo(n,r,i),o=new Set(t),s=Ho(e,t,a);function c(e,t){let n=Go(e,t,a.errorCallback);return n&&Bo(e,t,o),n}if(a.callback){Wo(e,s).then(()=>{let t=c(e,s);a.callback(t,t?void 0:s)});return}return c(e,s)?void 0:s}async function Wo(e,t){let n=e.getExtension(`KHR_parallel_shader_compile`),r=n?(e,t)=>e.getProgramParameter(t,n.COMPLETION_STATUS_KHR):()=>!0,i=0;do await Vo(i),i=1e3/60;while(!r(e,t))}function Go(e,t,n){if(n||=qi,!e.getProgramParameter(t,$i)){let r=e.getProgramInfoLog(t);return n(`Error in program linking: ${r}`),`${r}\n${e.getAttachedShaders(t).map(t=>Io(e,e.getShaderParameter(t,e.SHADER_TYPE),t,n)).filter(e=>e).join(`
`)}`}}function Ko(e,t,n,r,i){return Uo(e,t,n,r,i)}function qo(e){let t=e.name;return t.startsWith(`gl_`)||t.startsWith(`webgl_`)}var Jo=/(\.|\[|]|\w+)/g,Yo=e=>e>=`0`&&e<=`9`;function Xo(e,t,n,r){let i=e.split(Jo).filter(e=>e!==``),a=0,o=``;for(;;){let e=i[a++];o+=e;let s=Yo(e[0]),c=s?parseInt(e):e;if(s&&(o+=i[a++]),a===i.length){n[c]=t;break}{let e=i[a++],t=e===`[`,s=n[c]||(t?[]:{});n[c]=s,n=s,r[o]=r[o]||function(e){return function(t){es(e,t)}}(s),o+=e}}}function Zo(e,t){let n=0;function r(t,r,i){let a=r.name.endsWith(`[0]`),o=r.type,s=Y[o];if(!s)throw Error(`unknown type: 0x${o.toString(16)}`);let c;if(s.bindPoint){let t=n;n+=r.size,c=a?s.arraySetter(e,o,t,i,r.size):s.setter(e,o,t,i,r.size)}else c=s.arraySetter&&a?s.arraySetter(e,i):s.setter(e,i);return c.location=i,c}let i={},a={},o=e.getProgramParameter(t,ra);for(let n=0;n<o;++n){let o=e.getActiveUniform(t,n);if(qo(o))continue;let s=o.name;s.endsWith(`[0]`)&&(s=s.substr(0,s.length-3));let c=e.getUniformLocation(t,o.name);if(c){let e=r(t,o,c);i[s]=e,Xo(s,e,a,i)}}return i}function Qo(e,t){let n={},r=e.getProgramParameter(t,aa);for(let i=0;i<r;++i){let r=e.getTransformFeedbackVarying(t,i);n[r.name]={index:i,type:r.type,size:r.size}}return n}function $o(e,t){let n=e.getProgramParameter(t,ra),r=[],i=[];for(let a=0;a<n;++a){i.push(a),r.push({});let n=e.getActiveUniform(t,a);r[a].name=n.name}[[`UNIFORM_TYPE`,`type`],[`UNIFORM_SIZE`,`size`],[`UNIFORM_BLOCK_INDEX`,`blockNdx`],[`UNIFORM_OFFSET`,`offset`]].forEach(function(n){let a=n[0],o=n[1];e.getActiveUniforms(t,i,e[a]).forEach(function(e,t){r[t][o]=e})});let a={},o=e.getProgramParameter(t,oa);for(let n=0;n<o;++n){let r=e.getActiveUniformBlockName(t,n),i={index:e.getUniformBlockIndex(t,r),usedByVertexShader:e.getActiveUniformBlockParameter(t,n,sa),usedByFragmentShader:e.getActiveUniformBlockParameter(t,n,ca),size:e.getActiveUniformBlockParameter(t,n,la),uniformIndices:e.getActiveUniformBlockParameter(t,n,ua)};i.used=i.usedByVertexShader||i.usedByFragmentShader,a[r]=i}return{blockSpecs:a,uniformData:r}}function es(e,t){for(let n in t){let r=e[n];typeof r==`function`?r(t[n]):es(e[n],t[n])}}function ts(e,...t){let n=e.uniformSetters||e,r=t.length;for(let e=0;e<r;++e){let r=t[e];if(Array.isArray(r)){let e=r.length;for(let t=0;t<e;++t)ts(n,r[t])}else for(let e in r){let t=n[e];t&&t(r[e])}}}function ns(e,t){let n={},r=e.getProgramParameter(t,ia);for(let i=0;i<r;++i){let r=e.getActiveAttrib(t,i);if(qo(r))continue;let a=e.getAttribLocation(t,r.name),o=Q[r.type],s=o.setter(e,a,o);s.location=a,n[r.name]=s}return n}function rs(e,t){for(let n in t){let r=e[n];r&&r(t[n])}}function is(e,t,n){n.vertexArrayObject?e.bindVertexArray(n.vertexArrayObject):(rs(t.attribSetters||t,n.attribs),n.indices&&e.bindBuffer(Zi,n.indices))}function as(e,t){let n=Zo(e,t),r=ns(e,t),i={program:t,uniformSetters:n,attribSetters:r,uniformLocations:Object.fromEntries(Object.entries(n).map(([e,t])=>[e,t.location])),attribLocations:Object.fromEntries(Object.entries(r).map(([e,t])=>[e,t.location]))};return ji(e)&&(i.uniformBlockSpec=$o(e,t),i.transformFeedbackInfo=Qo(e,t)),i}var os=/\s|{|}|;/;function ss(e,t,n,r,i){let a=Lo(n,r,i),o=[];if(t=t.map(function(e){if(!os.test(e)){let t=Ji(e);if(t)e=t.text;else{let t=`no element with id: ${e}`;a.errorCallback(t),o.push(t)}}return e}),o.length)return Fo(a,``);let s=a.callback;s&&(a.callback=(t,n)=>{s(t,t?void 0:as(e,n))});let c=Ko(e,t,a);return c?as(e,c):null}var cs=4,ls=5123;function us(e,t,n,r,i,a){n=n===void 0?cs:n;let o=t.indices,s=t.elementType,c=r===void 0?t.numElements:r;i=i===void 0?0:i,s||o?a===void 0?e.drawElements(n,c,s===void 0?ls:t.elementType,i):e.drawElementsInstanced(n,c,s===void 0?ls:t.elementType,i,a):a===void 0?e.drawArrays(n,i,c):e.drawArraysInstanced(n,i,c,a)}var ds=6402,fs=33190,ps=36012,ms=35056,hs=36013,gs=32854,_s=32855,vs=36194,ys=33189,bs=6401,xs=36168,Ss=34041,Cs=36096,ws=36128,Ts=33306,$={};$[Ss]=Ts,$[bs]=ws,$[xs]=ws,$[ds]=Cs,$[ys]=Cs,$[fs]=Cs,$[ps]=Cs,$[ms]=Ts,$[hs]=Ts;var Es={};Es[gs]=!0,Es[_s]=!0,Es[vs]=!0,Es[Ss]=!0,Es[ys]=!0,Es[bs]=!0,Es[xs]=!0;var Ds={addExtensionsToContext:!0},Os=/^(.*?)_/;function ks(e,t){Mi(e,0);let n=e.getExtension(t);if(n){let r={},i=Os.exec(t)[1],a=`_`+i;for(let t in n){let o=n[t],s=typeof o==`function`,c=s?i:a,l=t;t.endsWith(c)&&(l=t.substring(0,t.length-c.length)),e[l]===void 0?s?e[l]=function(e){return function(){return e.apply(n,arguments)}}(o):(e[l]=o,r[l]=o):!s&&e[l]!==o&&Jr(l,e[l],o,t)}r.constructor={name:n.constructor.name},Mi(r,0)}return n}var As=`ANGLE_instanced_arrays.EXT_blend_minmax.EXT_color_buffer_float.EXT_color_buffer_half_float.EXT_disjoint_timer_query.EXT_disjoint_timer_query_webgl2.EXT_frag_depth.EXT_sRGB.EXT_shader_texture_lod.EXT_texture_compression_bptc.EXT_texture_compression_rgtc.EXT_texture_filter_anisotropic.OES_element_index_uint.OES_standard_derivatives.OES_texture_float.OES_texture_float_linear.OES_texture_half_float.OES_texture_half_float_linear.OES_vertex_array_object.WEBGL_color_buffer_float.WEBGL_compressed_texture_atc.WEBGL_compressed_texture_etc1.WEBGL_compressed_texture_etc.WEBGL_compressed_texture_pvrtc.WEBGL_compressed_texture_s3tc.WEBGL_compressed_texture_s3tc_srgb.WEBGL_depth_texture.WEBGL_draw_buffers`.split(`.`);function js(e){for(let t=0;t<As.length;++t)ks(e,As[t])}function Ms(e,t){let n=[`webgl2`,`webgl`,`experimental-webgl`],r=null;for(let i=0;i<n.length;++i)if(r=e.getContext(n[i],t),r){Ds.addExtensionsToContext&&js(r);break}return r}function Ns(e,t){return Ms(e,t)}function Ps(e,t){t||=1,t=Math.max(0,t);let n=e.clientWidth*t|0,r=e.clientHeight*t|0;return e.width!==n||e.height!==r?(e.width=n,e.height=r,!0):!1}var Fs=150,Is=`
attribute float a_index;
uniform vec2 u_resolution;
uniform float u_time;
varying float v_color_type;
varying float v_intensity_base;

float hash2(vec2 p) {
  return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453123);
}

void main() {
  float seed = a_index * 123.456;
  
  float speed_rand = hash2(vec2(seed, 1.1));
  float size_rand = hash2(vec2(seed, 2.2));
  float y_rand = hash2(vec2(seed, 3.3));
  float x_rand = hash2(vec2(seed, 4.4));
  float blink_rand = hash2(vec2(seed, 5.5));
  float color_type_rand = hash2(vec2(seed, 6.6));

  float aspect = u_resolution.x / u_resolution.y;
  float speed = 0.008 + speed_rand * 0.024;
  float size = 0.0006 + 0.0032 * pow(size_rand, 3.8);
  
  float y = -0.45 + y_rand * 0.9;
  
  float margin = 0.05;
  float width = aspect + margin * 2.0;
  float x = fract(x_rand + u_time * speed);
  x = x * width - (aspect * 0.5 + margin);
  
  float wave = sin(u_time * 0.3 + y_rand * 6.283) * 0.005;
  
  float ndc_x = x / (aspect * 0.5);
  float ndc_y = (y + wave) / 0.5;
  
  gl_Position = vec4(ndc_x, ndc_y, 0.0, 1.0);
  
  // Point size in pixels. 
  float pointSize = size * u_resolution.y * 3.5;
  gl_PointSize = max(2.0, pointSize);
  
  float blink = 0.3 + 0.7 * sin(u_time * (1.0 + blink_rand * 2.5) + x_rand * 6.283);
  v_intensity_base = blink;
  v_color_type = color_type_rand;
}
`,Ls=`
precision mediump float;
uniform vec3 u_particle_color;
uniform vec3 u_particle_accent_color;

varying float v_color_type;
varying float v_intensity_base;

void main() {
  vec2 pc = gl_PointCoord - 0.5;
  float dist = length(pc);
  
  float alpha = smoothstep(0.5, 0.1, dist) * v_intensity_base;
  if (alpha < 0.01) discard;
  
  vec3 baseColor = v_color_type > 0.90 ? u_particle_accent_color : u_particle_color;
  
  // Pre-multiplied alpha blending
  gl_FragColor = vec4(baseColor * alpha, alpha);
}
`,Rs=({theme:e,isDaylight:r,paused:i=!1})=>{let a=(0,N.useRef)(null),o=(0,N.useRef)(null),s=(0,N.useRef)(0),c=(0,N.useRef)(null),l=Te(e.primaryColor)||(r?{r:0,g:0,b:0}:{r:255,g:255,b:255}),u=[l.r/255,l.g/255,l.b/255],d=Te(e.accentColor)||l,f=[d.r/255,d.g/255,d.b/255],p=r?[1,1,1]:[0,0,0],m=(0,N.useRef)(i),h=(0,N.useRef)(u),g=(0,N.useRef)(f),_=(0,N.useRef)(p);return m.current=i,h.current=u,g.current=f,_.current=p,(0,N.useEffect)(()=>{let e=a.current;if(!e)return;let r=Ns(e,{alpha:!1,depth:!1,antialias:!1});if(!r)return;let i=ss(r,[Is,Ls],e=>{console.error(`SoraBackground twgl program error:`,e)});if(!i)return;let l=new Float32Array(Fs);for(let e=0;e<Fs;e++)l[e]=e;let u=Ai(r,{a_index:{numComponents:1,data:l}}),d=null,f=()=>{o.current===null&&(o.current=t(p))},p=t=>{if(o.current=null,!m.current&&d!==null){let e=(t-d)/1e3;s.current+=e}d=m.current?null:t,Ps(e),r.viewport(0,0,r.canvas.width,r.canvas.height);let n=_.current;r.clearColor(n[0],n[1],n[2],1),r.clear(r.COLOR_BUFFER_BIT),r.enable(r.BLEND),r.blendFunc(r.ONE,r.ONE_MINUS_SRC_ALPHA);let a={u_resolution:[r.canvas.width,r.canvas.height],u_time:s.current,u_particle_color:h.current,u_particle_accent_color:g.current};r.useProgram(i.program),is(r,i,u),ts(i,a),us(r,u,r.POINTS),m.current||f()},v=new ResizeObserver(f);return v.observe(e),c.current=f,f(),()=>{c.current=null,v.disconnect(),o.current!==null&&(n(o.current),o.current=null),r.deleteProgram(i.program),u.attribs&&u.attribs.a_index&&u.attribs.a_index.buffer&&r.deleteBuffer(u.attribs.a_index.buffer)}},[]),(0,N.useEffect)(()=>{c.current?.()},[i,r,e.primaryColor,e.accentColor]),(0,P.jsx)(`canvas`,{ref:a,className:`absolute inset-0 w-full h-full block pointer-events-none`,style:{width:`100%`,height:`100%`,willChange:`transform`,transform:`translateZ(0)`}})},zs=({t:e,isDaylight:t,theme:n,controlCardBg:r,tuning:i,onTuningChange:a})=>{let o=A(n.secondaryColor,t?.18:.16);return(0,P.jsxs)(`div`,{className:`rounded-[24px] border p-4 space-y-5`,style:{backgroundColor:r,borderColor:o},children:[(0,P.jsx)(`div`,{className:`space-y-1`,children:(0,P.jsx)(`div`,{className:`text-sm font-medium`,style:{color:n.primaryColor},children:e(`options.soraBackgroundSettings`)})}),(0,P.jsx)(F,{label:e(`options.soraBlank`),description:e(`options.soraBlankDesc`),checked:i.blank,onChange:e=>a?.({blank:e}),theme:n})]})},Bs=i({default:()=>Vs}),Vs=qe({mode:`sora`,order:50,labelKey:`options.visualizerBackgroundModeSora`,labelFallback:`Sora`,render:({config:e,theme:t,isDaylight:n,paused:r,staticMode:i})=>(0,P.jsx)(`div`,{className:`absolute inset-0 z-0`,style:{backgroundColor:n?`#ffffff`:`#000000`},children:!e?.sora?.tuning?.blank&&(0,P.jsx)(Rs,{theme:t,isDaylight:n,paused:r||i})}),renderSettingsPanel:({config:e,actions:t,t:n,isDaylight:r,theme:i,controlCardBg:a})=>(0,P.jsx)(zs,{t:n,isDaylight:r,theme:i,controlCardBg:a,tuning:e?.sora?.tuning??De,onTuningChange:t?.sora?.onTuningChange}),renderQuickControls:({config:e,actions:t,t:n,theme:r})=>{let i=e?.sora?.tuning??De;return(0,P.jsx)(Ye,{active:i.blank,theme:r,label:n(`options.soraBlank`),onToggle:()=>t?.sora?.onTuningChange?.({blank:!i.blank}),children:(0,P.jsx)(u,{size:14})})},resetSettings:e=>e?.sora?.onResetTuning?.()}),Hs=({urlBackgroundList:e=[],urlBackgroundSelectedId:t=null})=>{let n=(0,N.useMemo)(()=>O(e.find(e=>e.id===t)),[e,t]),r=(0,N.useRef)(null),[i,a]=(0,N.useState)(!1);return(0,N.useEffect)(()=>{a(!1);let e=r.current;if(!e)return;let t=e.getBoundingClientRect();if(t.width>0&&t.height>0){a(!0);return}let n=new ResizeObserver(e=>{for(let t of e){let{width:e,height:r}=t.contentRect;e>0&&r>0&&(a(!0),n.disconnect())}});return n.observe(e),()=>{n.disconnect()}},[n]),n?.url?(0,P.jsxs)(`div`,{ref:r,className:`absolute inset-0 z-0 overflow-hidden`,children:[i&&(0,P.jsx)(`iframe`,{src:n.url,title:n.note||n.url,className:`w-full h-full border-0`,style:{pointerEvents:`none`},sandbox:`allow-scripts`,allowFullScreen:!0},n.url),(0,P.jsx)(`div`,{className:`absolute inset-0`,style:{background:`linear-gradient(to bottom, rgba(0,0,0,0.15), rgba(0,0,0,0.35))`,pointerEvents:`none`}})]}):null},Us=()=>`url-bg-${Date.now()}-${Math.random().toString(36).slice(2,8)}`,Ws=({t:e,isDaylight:t,theme:n,controlCardBg:r,urlBackgroundList:i=[],urlBackgroundSelectedId:a=null,onAddUrlBackgroundItem:o,onUpdateUrlBackgroundItem:s,onDeleteUrlBackgroundItem:l,onSetUrlBackgroundSelectedId:u})=>{let[d,_]=(0,N.useState)(!1),[v,y]=(0,N.useState)(null),[x,S]=(0,N.useState)(``),[C,w]=(0,N.useState)(``),T=(0,N.useCallback)(()=>{S(``),w(``),_(!1),y(null)},[]),E=(0,N.useCallback)(()=>{let e=b(x);if(!e)return;let t={id:Us(),url:e,note:C.trim()||e};o?.(t),u?.(t.id),T()},[x,C,o,u,T]),D=(0,N.useCallback)(e=>{y(e.id),S(e.url),w(e.note)},[]),ee=(0,N.useCallback)(()=>{if(!v)return;let e=b(x);e&&(s?.(v,{url:e,note:C.trim()||e}),T())},[v,x,C,s,T]),te=(0,N.useCallback)(e=>{l?.(e)},[l]),ne=(0,N.useCallback)(e=>{u?.(e)},[u]),O=A(n.secondaryColor,t?.18:.16),re=A(n.backgroundColor,t?.24:.34),ie=A(n.backgroundColor,t?.42:.52);return(0,P.jsxs)(`div`,{className:`rounded-[24px] border p-4 space-y-4`,style:{backgroundColor:r,borderColor:O},children:[(0,P.jsxs)(`div`,{className:`space-y-1`,children:[(0,P.jsx)(`div`,{className:`text-sm font-medium`,style:{color:n.primaryColor},children:e(`options.urlBackgroundSettings`)}),(0,P.jsx)(`div`,{className:`text-xs opacity-70`,style:{color:n.secondaryColor},children:e(`options.urlBackgroundSettingsDesc`)})]}),i.length>0&&(0,P.jsx)(`div`,{className:`space-y-2`,children:i.map(r=>(0,P.jsx)(`div`,{className:`rounded-2xl border p-3 transition-all`,style:{borderColor:r.id===a?n.accentColor:O,backgroundColor:r.id===a?A(n.accentColor,t?.1:.16):re},children:v===r.id?(0,P.jsxs)(`div`,{className:`space-y-2`,children:[(0,P.jsx)(`input`,{type:`url`,value:x,onChange:e=>S(e.target.value),placeholder:`https://example.com`,className:`w-full rounded-xl border px-3 py-2 text-sm outline-none`,style:{backgroundColor:ie,borderColor:O,color:n.primaryColor}}),(0,P.jsx)(`input`,{type:`text`,value:C,onChange:e=>w(e.target.value),placeholder:e(`options.urlBackgroundNotePlaceholder`),className:`w-full rounded-xl border px-3 py-2 text-sm outline-none`,style:{backgroundColor:ie,borderColor:O,color:n.primaryColor}}),(0,P.jsxs)(`div`,{className:`flex gap-2 justify-end`,children:[(0,P.jsx)(`button`,{type:`button`,onClick:T,className:`h-8 w-8 rounded-full border flex items-center justify-center transition-colors hover:bg-white/10`,style:{borderColor:O,color:n.secondaryColor},children:(0,P.jsx)(h,{size:14})}),(0,P.jsx)(`button`,{type:`button`,onClick:ee,disabled:!x.trim(),className:`h-8 w-8 rounded-full border flex items-center justify-center transition-colors hover:bg-white/10 disabled:opacity-40`,style:{borderColor:n.accentColor,color:n.accentColor},children:(0,P.jsx)(g,{size:14})})]})]}):(0,P.jsxs)(`div`,{className:`flex items-center gap-3`,children:[(0,P.jsxs)(`button`,{type:`button`,onClick:()=>ne(r.id),className:`flex-1 text-left min-w-0`,children:[(0,P.jsx)(`div`,{className:`text-sm font-medium truncate`,style:{color:n.primaryColor},children:r.note}),(0,P.jsx)(`div`,{className:`text-xs opacity-60 truncate mt-0.5`,style:{color:n.secondaryColor},children:r.url})]}),(0,P.jsxs)(`div`,{className:`flex items-center gap-1 shrink-0`,children:[(0,P.jsx)(`button`,{type:`button`,onClick:()=>D(r),className:`h-7 w-7 rounded-full border flex items-center justify-center transition-colors hover:bg-white/10`,style:{borderColor:O,color:n.secondaryColor},children:(0,P.jsx)(m,{size:12})}),(0,P.jsx)(`button`,{type:`button`,onClick:()=>te(r.id),className:`h-7 w-7 rounded-full border flex items-center justify-center transition-colors hover:bg-red-500/10`,style:{borderColor:O,color:n.secondaryColor},children:(0,P.jsx)(c,{size:12})})]})]})},r.id))}),d?(0,P.jsxs)(`div`,{className:`space-y-2 rounded-2xl border p-3`,style:{borderColor:O,backgroundColor:re},children:[(0,P.jsx)(`input`,{type:`url`,value:x,onChange:e=>S(e.target.value),placeholder:`https://example.com`,autoFocus:!0,className:`w-full rounded-xl border px-3 py-2 text-sm outline-none`,style:{backgroundColor:ie,borderColor:O,color:n.primaryColor}}),(0,P.jsx)(`input`,{type:`text`,value:C,onChange:e=>w(e.target.value),placeholder:e(`options.urlBackgroundNotePlaceholder`),className:`w-full rounded-xl border px-3 py-2 text-sm outline-none`,style:{backgroundColor:ie,borderColor:O,color:n.primaryColor}}),(0,P.jsxs)(`div`,{className:`flex gap-2 justify-end`,children:[(0,P.jsx)(`button`,{type:`button`,onClick:T,className:`h-8 w-8 rounded-full border flex items-center justify-center transition-colors hover:bg-white/10`,style:{borderColor:O,color:n.secondaryColor},children:(0,P.jsx)(h,{size:14})}),(0,P.jsx)(`button`,{type:`button`,onClick:E,disabled:!x.trim(),className:`h-8 w-8 rounded-full border flex items-center justify-center transition-colors hover:bg-white/10 disabled:opacity-40`,style:{borderColor:n.accentColor,color:n.accentColor},children:(0,P.jsx)(g,{size:14})})]})]}):(0,P.jsxs)(`button`,{type:`button`,onClick:()=>{S(``),w(``),_(!0)},className:`flex h-10 w-full items-center justify-center gap-2 rounded-2xl border px-4 text-sm font-medium transition-colors hover:bg-white/5`,style:{borderColor:O,color:n.primaryColor},children:[(0,P.jsx)(f,{size:16}),e(`options.urlBackgroundAdd`)]}),i.length===0&&!d&&(0,P.jsxs)(`div`,{className:`flex flex-col items-center gap-2 py-3 opacity-50`,children:[(0,P.jsx)(p,{size:24,style:{color:n.secondaryColor}}),(0,P.jsx)(`div`,{className:`text-xs`,style:{color:n.secondaryColor},children:e(`options.urlBackgroundEmpty`)})]})]})},Gs=i({default:()=>Ks}),Ks=qe({mode:`url`,order:40,labelKey:`options.visualizerBackgroundModeUrl`,labelFallback:`Embed`,render:({config:e})=>(0,P.jsx)(Hs,{urlBackgroundList:e?.url?.items,urlBackgroundSelectedId:e?.url?.selectedId}),renderSettingsPanel:({config:e,actions:t,...n})=>(0,P.jsx)(Ws,{...n,urlBackgroundList:e?.url?.items,urlBackgroundSelectedId:e?.url?.selectedId,onAddUrlBackgroundItem:t?.url?.onAdd,onUpdateUrlBackgroundItem:t?.url?.onUpdate,onDeleteUrlBackgroundItem:t?.url?.onDelete,onSetUrlBackgroundSelectedId:t?.url?.onSelect})}),{entries:qs,byMode:Js}=(e=>{let t=Object.entries(e).map(([e,t])=>{if(!t.default)throw Error(`[VisualizerBackgroundRegistry] Missing default export in ${e}`);return t.default}),n={};return t.forEach(e=>{if(n[e.mode])throw Error(`[VisualizerBackgroundRegistry] Duplicate background mode "${e.mode}"`);n[e.mode]=e}),{entries:[...t].sort((e,t)=>e.order-t.order),byMode:n}})(Object.assign({"./common/entry.tsx":ft,"./latent/entry.tsx":Zt,"./monet/entry.tsx":Yn,"./nomand/entry.tsx":wr,"./sora/entry.tsx":Bs,"./url/entry.tsx":Gs}));C(`VisualizerBackgroundRegistry`,qs.map(e=>e.mode),T);var Ys=e=>typeof e==`string`&&!!Js[e],Xs=e=>Js[e]??Js.latent,Zs=(e,t)=>{let n=Xs(e),r=t(n.labelKey);return!r||r===n.labelKey?n.labelFallback:r},Qs=e=>!Js[e.mode]&&(Js[e.mode]=e,qs.push(e),qs.sort((e,t)=>e.order-t.order),!0),$s=e=>{if(!Js[e])return!1;delete Js[e];let t=qs.findIndex(t=>t.mode===e);return t>=0&&qs.splice(t,1),!0};export{Ys as a,Ke as c,Xs as i,He as l,Qs as n,$s as o,Zs as r,rt as s,qs as t};