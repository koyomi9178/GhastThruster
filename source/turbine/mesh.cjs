const fs=require('fs');
const m=JSON.parse(fs.readFileSync('../design/models/C-TwinTurbine.bbmodel','utf8'));
const root='resources/assets/ghast_thruster/';
for(const d of ['textures/item','models/item','items'])fs.mkdirSync(root+d,{recursive:true});
const group=new Map();
for(const g of m.outliner)for(const id of g.children)group.set(id,g.name);
const mats=[[],[],[],[]],elements=[];
const dims=m.resolution.width;
const pixels=Buffer.from(m.textures[0].source.split(',')[1],'base64');
if(dims!==m.resolution.height||pixels.readUInt32BE(16)!==dims)throw Error('atlas mismatch');
fs.writeFileSync(root+'textures/item/twin.png',pixels);
const faces=[['south',2,1,0,1,1,-1],['north',2,-1,0,1,-1,-1],['east',0,1,2,1,-1,-1],['west',0,-1,2,1,1,-1],['up',1,1,0,2,1,1],['down',1,-1,0,2,1,-1]];
let boxes=m.elements.map(e=>{
 let g=group.get(e.uuid),rotor=g.startsWith('Rotor'),sign=g.endsWith('L')?-1:1;
 let part=rotor?(sign<0?1:2):['ember','flame','core'].includes(e.name)?3:0;
 // Maintain radial clearance for the blade tips over the entire rotation.
 let fit=p=>rotor&&e.name==='blade'?[10*sign+(p[0]-10*sign)*.77,9+(p[1]-9)*.77,p[2]]:p.slice();
 return {e,part,lo:fit(e.from),hi:fit(e.to)};
});
const brace=boxes.find(o=>o.e.name==='casing');
for(let s of [-1,1])boxes.push({e:brace.e,part:0,lo:[s*3.2-.8,3,-7.7],hi:[s*3.2+.8,14,-4.4]});
let toItem=(p)=>p.map((v,i)=>+(8+(v-[0,9.7,1.5][i])*.375).toFixed(5));
for(let o of boxes){
 let {lo,hi,e,part}=o;
 let item={from:toItem(lo),to:toItem(hi),faces:{}};
 for(let [key,n,s,a,b,sa,sb] of faces){
  const coord=(s>0?hi:lo)[n];
  const covered=boxes.some(k=>k!==o&&part===k.part&&k.lo[a]<=lo[a]&&k.hi[a]>=hi[a]&&k.lo[b]<=lo[b]&&k.hi[b]>=hi[b]&&k.lo[n]<=coord+s*.0001&&k.hi[n]>=coord+s*.0001);
  if(covered)continue;
  let uv=e.faces[key].uv;
  item.faces[key]={uv:uv.map(v=>v*16/dims),texture:'#skin'};
  const axis=[0,0,0];axis[n]=s;
  // Each face is wound outwards in Blockbench coordinates.
  for(let [i,j] of [[0,0],[0,1],[1,1],[1,0]]){
   const p=[0,0,0];p[n]=coord;p[a]=(i===(sa>0?1:0)?hi:lo)[a];p[b]=(j===(sb>0?1:0)?hi:lo)[b];
   if(part===1||part===2){p[0]-=part===1?-10:10;p[1]-=9;}
   mats[part].push(...p,uv[2*i]/dims,uv[2*j+1]/dims,...axis);
  }
 }
 if(Object.keys(item.faces).length)elements.push(item);
}
const f=fs.openSync('resources/jet-twin.bin','w');
for(let list of mats){
 let buf=Buffer.alloc(4+4*list.length);
 buf.writeInt32BE(list.length);
 list.forEach((v,i)=>buf.writeFloatBE(v,4+i*4));
 fs.writeSync(f,buf);
}
fs.closeSync(f);
const t=(r,s,y=0)=>({rotation:r,translation:[0,y,0],scale:[s,s,s]});
let json={textures:{skin:'ghast_thruster:item/twin',particle:'#skin'},gui_light:'side',display:{
 gui:t([18,-22,0],.96),ground:t([0,0,0],.52,2),fixed:t([0,180,0],1),on_shelf:t([0,180,0],.98),
 firstperson_righthand:t([0,-32,0],.56,1),firstperson_lefthand:t([0,32,0],.56,1),
 thirdperson_righthand:t([55,-40,0],.48,2),thirdperson_lefthand:t([55,40,0],.48,2)},elements};
fs.writeFileSync(root+'models/item/twin.json',JSON.stringify(json));
fs.writeFileSync(root+'items/twin.json',JSON.stringify({model:{type:'minecraft:model',model:'ghast_thruster:item/twin'}}));
console.log('Mesh quads:',mats.map(l=>l.length/32),'item elements:',elements.length);
