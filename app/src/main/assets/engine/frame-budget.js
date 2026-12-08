// All upstream RAF clients share one physical frame. Preserve every callback and its real
// timestamp; only idle/hidden frames and work above the selected rate are skipped.
(()=>{
  const raf=window.requestAnimationFrame.bind(window),cancel=window.cancelAnimationFrame.bind(window);
  const jobs=new Map(),sleepingAnimations=new Set();let next=0,pending=0,timer=0,deadline=0,budgetRate=0,awake=true;
  function interval(){
    const rate=window.foliaFrameRate||30;
    if(rate!==budgetRate){budgetRate=rate;deadline=0}
    return 1000/rate;
  }
  function schedule(){
    if(!awake||!jobs.size||pending||timer)return;
    interval();const delay=deadline-performance.now();
    if(delay>2)timer=setTimeout(()=>{timer=0;scheduleFrame()},Math.max(1,delay-1.5));
    else scheduleFrame();
  }
  function scheduleFrame(){if(awake&&jobs.size&&!pending)pending=raf(flush)}
  function flush(now){
    pending=0;if(!awake)return;
    // A native 144 Hz vsync can arrive before a requested 120 Hz deadline, even after the timer.
    // Check real dispatch time here too. Retain the fractional deadline so 120 Hz does not
    // collapse to every second native frame; after a long stall start a fresh budget.
    const span=interval(),actual=performance.now();
    if(deadline&&actual+.4<deadline){schedule();return}
    deadline=!deadline||actual-deadline>span?actual+span:deadline+span;
    const frame=[...jobs];
    for(const [id,callback]of frame){
      if(!jobs.delete(id))continue;
      try{callback(now)}catch(error){setTimeout(()=>{throw error})}
    }
    schedule();
  }
  const request=callback=>{const id=++next;jobs.set(id,callback);schedule();return id};
  const cancelRequest=id=>{jobs.delete(id);if(!jobs.size){if(pending)cancel(pending);clearTimeout(timer);pending=timer=0}};
  window.requestAnimationFrame=request;
  window.cancelAnimationFrame=cancelRequest;
  // Upstream keeps its own "native RAF" alias and may restore it on a settings change.
  // Give it the same budget so those internal tickers cannot bypass the host's rate/power.
  window.__foliaNativeRequestAnimationFrame=request;
  window.__foliaNativeCancelAnimationFrame=cancelRequest;
  window.FoliaFrameBudget={inspect:()=>({awake,pending:jobs.size,rate:window.foliaFrameRate||30})};
  window.addEventListener('folia-power',event=>{
    awake=!!event.detail;
    document.documentElement.toggleAttribute('data-folia-sleep',!awake);
    if(!awake){
      if(pending)cancel(pending);clearTimeout(timer);pending=timer=0;
      for(const animation of document.getAnimations())if(animation.playState==='running'){
        sleepingAnimations.add(animation);animation.pause();
      }
    }else {
      for(const animation of sleepingAnimations)if(animation.playState==='paused')animation.play();
      sleepingAnimations.clear();deadline=0;schedule();
    }
  });
})();
