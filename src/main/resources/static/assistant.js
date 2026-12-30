const output=document.querySelector('#result'), input=document.querySelector('textarea');
async function run(action){
  const clear=action==='clear',remember=action==='save';
  if(clear&&!confirm('Delete all your saved notes?'))return;
  if(!clear&&!input.value.trim()){input.focus();return;}
  const buttons=document.querySelectorAll('button');
  buttons.forEach(b=>b.disabled=true);
  output.textContent='Working locally…';
  try{
    const csrf=await (await fetch('/api/token')).json();
    const res=await fetch(clear?'/api/notes':'/api/process',{
      method:clear?'DELETE':'POST',
      headers:{[csrf.header]:csrf.token,'Content-Type':'application/json'},
      body:clear?undefined:JSON.stringify({text:input.value,remember})
    });
    if(!res.ok||res.redirected)throw Error();
    output.textContent=await res.text();
    if(remember)input.value='';
  }catch{output.textContent='Request failed. Refresh to sign in again or check the model and database logs.';}
  finally{buttons.forEach(b=>b.disabled=false);}
}
for(const b of document.querySelectorAll('button'))b.onclick=()=>run(b.id);
