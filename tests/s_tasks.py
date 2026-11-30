SEED='demo'
W="await T.w(450);"
# Tasks were removed from the app (existing tasks are kept, hidden). These checks replace the old Tasks tests.
CASES=[
 ('TRM-01','Removed','Tasks: no tab, Create entry, Spaces tile or Today tile',"(async()=>{showTab('pgToday');renderHome();await T.w(300);const tabs=T.qa('#tabbar .tab').filter(x=>T.vis(x)).map(x=>x.textContent.trim());T.click('#tabbar .navFab');"+W+"const a=T.qa('#actionSheet [data-add-action]').filter(x=>T.vis(x)).map(x=>x.getAttribute('data-add-action'));closeSheet();const sp=T.qa('.hmSpaceGrid button').filter(x=>T.vis(x)).map(x=>x.textContent.trim());const tl=T.qa('.hmG3t[data-hmg=tasks]').filter(x=>T.vis(x)).length;return T.ok(!tabs.includes('Tasks')&&!a.includes('task')&&!sp.includes('Tasks')&&!tl,tabs+' | '+a+' | '+sp)})()"),
 ('TRM-02','Removed','Tasks page redirects to Home; Modules has no Tasks switch',"(async()=>{showTab('pgTasks');await T.w(250);const pg=T.page();showTab('pgSet');await T.w(250);T.qa('#setCardGrid .setCard2').find(c=>/^Modules/.test(c.textContent.trim())).click();await T.w(300);const rows=T.qa('#pgSet .setRow .setT').filter(x=>T.vis(x)).map(x=>x.textContent.trim());return T.ok(pg==='pgToday'&&!rows.includes('Tasks'),pg+' | '+rows)})()"),
 ('TRM-03','Removed','Existing tasks are kept (hidden), not deleted',"(async()=>{const n=state.tasks.length;persist({now:true});await T.w(300);return T.ok(n>0&&state.tasks.length===n&&state.set.modules.tasks===false,n+' tasks kept')})()"),
 ('TRM-04','Removed','AI declines task requests and leaves tasks out of its context',"(async()=>{const a=aiExtractJson(JSON.stringify({action:'add_task',params:{title:'x'}}));const p=uaiPrompt('hi','');return T.ok(a.action==='query'&&/Tasks/.test(a.message)&&/tasks\\/to-dos/.test(p),a.message)})()"),
]
