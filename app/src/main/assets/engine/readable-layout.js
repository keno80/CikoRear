// Tempera's minimum-size adaptation is independent of the original Sonnet renderer.
export function temperaPlacements(glyphs,width,height){
  const unit=window.__foliaTypeUnit??1;
  const safe=window.__foliaRearViewport??{left:0,top:0,width,height};
  // Preserve the original collage when already legible. Reflow only scenes with tiny support ink.
  if(glyphs.some(g=>g.fontSize<52*unit)){
    const rows=[[]];let used=0;
    for(const g of glyphs){const size=Math.max(54*unit,g.fontSize),advance=size*1.04;
      if(used&&used+advance>safe.width*.9){rows.push([]);used=0;}
      rows.at(-1).push({g,size,advance});used+=advance;
    }
    const heights=rows.map(row=>Math.max(...row.map(item=>item.size))*1.12);
    let y=safe.top+(safe.height-heights.reduce((a,b)=>a+b,0))/2;
    rows.forEach((row,r)=>{const width=row.reduce((n,item)=>n+item.advance,0);let x=safe.left+(safe.width-width)/2;
      row.forEach(({g,size,advance})=>{g.fontSize=size;g.x=x+advance/2;g.y=y+heights[r]/2; x+=advance;});y+=heights[r];
    });
  }
  window.__foliaReadableTempera={minimum:glyphs.length?Math.min(...glyphs.map(g=>g.fontSize)):0};
  return glyphs;
}
