// A visible character can contain several code points; keep its shaping sequence intact.
const segmenter=typeof Intl.Segmenter==='function'?new Intl.Segmenter(undefined,{granularity:'grapheme'}):null;
export function lyricGraphemes(text){
  if(segmenter)return Array.from(segmenter.segment(text),part=>part.segment);
  const out=[];let regional=0;
  for(const cp of Array.from(text)){
    const code=cp.codePointAt(0),mark=/\p{M}/u.test(cp)||code>=0x1f3fb&&code<=0x1f3ff||code>=0xe0020&&code<=0xe007f;
    const flag=code>=0x1f1e6&&code<=0x1f1ff;
    if(out.length&&(mark||cp==='\u200d'||out.at(-1).endsWith('\u200d')||cp==='\n'&&out.at(-1)==='\r'||flag&&regional%2===1))out[out.length-1]+=cp;
    else out.push(cp);
    regional=flag?regional+1:0;
  }
  return out;
}
export function protectLyricWords(words){
  const boundaries=new Set();let offset=0;
  for(const glyph of lyricGraphemes(words.map(word=>word.text).join(''))){offset+=glyph.length;boundaries.add(offset)}
  const out=[];let pending=null;offset=0;
  for(const word of words){
    pending=pending?{...pending,text:pending.text+word.text,startTime:Math.min(pending.startTime,word.startTime),endTime:Math.max(pending.endTime,word.endTime)}:{...word};
    offset+=word.text.length;
    if(boundaries.has(offset)){out.push(pending);pending=null}
  }
  if(pending)out.push(pending);
  return out;
}
