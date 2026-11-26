"""Run from project root: python scripts/analyze.py (numpy, pandas, matplotlib)."""
from pathlib import Path
import numpy as np
import pandas as pd
import matplotlib
matplotlib.use('Agg')
import matplotlib.pyplot as plt

ROOT = Path(__file__).resolve().parent.parent
RESULTS = ROOT / 'results'
PLOTS = RESULTS / 'plots'
PLOTS.mkdir(parents=True, exist_ok=True)
keys = ['implementation', 'operation', 'input_order', 'size']
frames = []
for name in ['bst', 'pq']:
    df = pd.read_csv(RESULTS / f'{name}_results.csv')
    assert not df[keys + ['trial']].duplicated().any()
    assert (df.groupby(keys).size() == 5).all()
    assert np.allclose(df.elapsed_ns / df.operations, df.ns_per_operation)
    df['benchmark'] = name
    frames.append(df)
data = pd.concat(frames, ignore_index=True)
summary = data.groupby(['benchmark'] + keys).ns_per_operation.agg(
    median='median', minimum='min', maximum='max',
    q1=lambda x: x.quantile(.25), q3=lambda x: x.quantile(.75), trials='count').reset_index()
summary.to_csv(RESULTS / 'performance_summary.csv', index=False)
colors = {'MyBST':'#b93636','MyPriorityQueue':'#b93636','TreeSet':'#376ca0','PriorityQueue':'#376ca0','LinkedList':'#37856b', 'ascending':'#37856b','random':'#376ca0','descending':'#b93636','sorted':'#b93636'}
fits = []

def model(impl, op, order):
    if op == 'peek': return None
    if op == 'height': return 'n' if order == 'sorted' else 'log n'
    if op == 'input_order_insert': return 'n' if impl == 'MyBST' and order == 'sorted' else 'log n'
    if op == 'input_order_offer':
        if impl == 'MyPriorityQueue': return 'constant' if order == 'ascending' else 'n'
        return 'log n' if order == 'ascending' else 'constant'
    if op == 'offer': return 'n' if impl == 'MyPriorityQueue' else 'constant'
    if op == 'poll': return 'constant' if impl == 'MyPriorityQueue' else 'log n'
    if op == 'top_five': return 'n^2' if impl == 'MyPriorityQueue' else 'n'
    if op == 'range_search': return 'n log n' if impl == 'LinkedList' else 'n'
    return 'n' if impl == 'LinkedList' else 'log n'

functions = {'constant':lambda n: np.ones_like(n), 'n':lambda n:n, 'log n':np.log2, 'n^2':lambda n:n*n, 'n log n':lambda n:n*np.log2(n)}

def draw(df, name, title, group, ylabel='Median ns per operation', scale=1, note='', height=False):
    fig, ax = plt.subplots(figsize=(8.4,5.2))
    fitfig, fax = plt.subplots(figsize=(8.4,5.2))
    for label, g in df.groupby(group, sort=False):
        label = label if isinstance(label,tuple) else (label,)
        g = g.sort_values('size')
        n = g['size'].to_numpy(float)
        y = g['median'].to_numpy(float)/scale
        lower = g.q1.to_numpy(float)/scale
        upper = g.q3.to_numpy(float)/scale
        legend = ' / '.join(label)
        color = colors.get(label[-1], colors.get(label[0], '#555555'))
        style = '--' if len(label)>1 and label[-1]=='sorted' else '-'
        if len(label)>1: color = colors[label[0]]
        ax.plot(n,y,marker='o',label=legend,color=color,linestyle=style)
        ax.fill_between(n,lower,upper,color=color,alpha=.13)
        impl, op, order = g.iloc[0][['implementation','operation','input_order']]
        kind = model(impl,op,order)
        if kind is None: continue
        x = functions[kind](n)
        if kind == 'constant': a,b = 0.,float(y.mean())
        else:
            # Fit a*g(n)+b, constrained to a >= 0 (growth cannot decrease).
            a,b = np.linalg.lstsq(np.column_stack([x,np.ones(len(x))]),y,rcond=None)[0]
            if a < 0: a,b = 0.,float(y.mean())
            elif a*x.min()+b < 0:
                # Constrain predicted values to be nonnegative on observed domain.
                z = x-x.min()
                a = max(0., float(np.dot(z,y)/np.dot(z,z)))
                b = -a*x.min()
        pred = a*x+b
        sst = np.sum((y-y.mean())**2)
        r2 = 1-np.sum((y-pred)**2)/sst if sst>0 else np.nan
        fits.append(dict(graph=name,implementation=impl,operation=op,input_order=order,model=kind,a=a,b=b,r_squared=r2,points=len(n),unit=ylabel))
        fax.scatter(n,y,color=color,marker='o' if style=='-' else 's',s=25)
        dense=np.geomspace(n.min(),n.max(),150)
        fax.plot(dense,a*functions[kind](dense)+b,color=color,linestyle=style,label=f'{legend}: {kind}, R²={r2:.3f}')
    for f,axis,ttl in [(fig,ax,title),(fitfig,fax,title+' — theoretical fit')]:
        axis.set_xscale('log'); axis.set_xlabel('Initial dataset size (games)'); axis.set_ylabel(ylabel)
        axis.set_title(ttl,loc='left',fontweight='bold',fontsize=13)
        axis.grid(True,alpha=.2); axis.spines[['top','right']].set_visible(False)
        if axis.get_legend_handles_labels()[0]:
            axis.legend(fontsize=8,frameon=False)
        if name=='pq_peek' and axis is ax: axis.set_yscale('log')
        footer = note or ('Points: median of 5 trials; shaded area: interquartile range.' if axis is ax else 'Least squares on medians; nonnegative slope and predictions; R² on original scale.')
        f.text(.1,.025,footer,fontsize=8,color='#555555',wrap=True)
        f.tight_layout(rect=[0,.07,1,1])
    fig.savefig(PLOTS/f'{name}.png',dpi=200); plt.close(fig)
    if name!='pq_peek': fitfig.savefig(PLOTS/f'{name}_fit.png',dpi=200)
    plt.close(fitfig)

for op,title in [('insert','BST insertion'),('search','BST searching'),('remove','BST removal'),('range_search','BST rating range search')]:
    draw(summary[(summary.benchmark=='bst') & (summary.operation==op)],f'bst_{op}',title,['implementation'])
draw(summary[summary.operation=='input_order_insert'],'bst_input_order','BST insertion by input order',['implementation','input_order'])
h = data[(data.operation=='input_order_insert') & (data.implementation=='MyBST')].groupby(keys).height.agg(median='median',q1=lambda x:x.quantile(.25),q3=lambda x:x.quantile(.75)).reset_index()
h['operation']='height'
draw(h,'bst_height','Custom BST height',['input_order'],ylabel='Median tree height (edges)')
for op,title in [('offer','Priority queue insertion'),('poll','Priority queue removal'),('peek','Priority queue peek'),('top_five','Top-five recommendation workload')]:
    draw(summary[(summary.benchmark=='pq') & (summary.operation==op)],f'pq_{op}',title,['implementation'],ylabel='Median ms per complete workload' if op=='top_five' else 'Median ns per operation',scale=1e6 if op=='top_five' else 1,note='Repeated peek may be optimized away; log y-axis; no curve fit.' if op=='peek' else '')
for impl,name in [('MyPriorityQueue','custom'),('PriorityQueue','java')]:
    draw(summary[(summary.operation=='input_order_offer') & (summary.implementation==impl)],f'pq_{name}_order',f'{impl} insertion by input order',['input_order'])
pd.DataFrame(fits).to_csv(RESULTS/'curve_fits.csv',index=False)
print(f'Validated {len(data)} measurements; generated 12 primary plots and 11 fit plots.')
