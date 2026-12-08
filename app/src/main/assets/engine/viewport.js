// Isolate vw/vh and WebGL sizing in a logical iframe. The Android parent has already removed cutouts.
const frame=document.getElementById('stage');
const parameters=new URLSearchParams(location.search).has('parameters');
const background=new URLSearchParams(location.search).has('background');
frame.src='./stage.html'+(parameters?'?parameters=1':background?'?background=1':'');
let latest=null,awake=true,glass=null;
function resize(){const width=document.documentElement.clientWidth,height=document.documentElement.clientHeight,scale=parameters?1:width/960;frame.style.width=`${parameters?width:960}px`;frame.style.height=`${height/scale}px`;frame.style.transform=`scale(${scale})`}
function post(type,value){frame.contentWindow?.postMessage({type,value},location.origin)}
window.FoliaRender={accept(value){latest={...latest,...value};post('folia-state',value)},power(value){awake=value;post('folia-active',value)},controls(value){glass=value;post('folia-controls',value)}};
window.addEventListener('message',e=>{if(e.origin!==location.origin||e.source!==frame.contentWindow)return;if(e.data?.type==='folia-boot'){if(latest)post('folia-state',latest);post('folia-active',awake);if(glass)post('folia-controls',glass)}});
window.addEventListener('resize',resize);resize();
