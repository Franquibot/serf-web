# Genera SERF.mdj compatible con StarUML 5–7 (formato JSON).
$ErrorActionPreference = 'Stop'
$out = Join-Path $PSScriptRoot 'SERF.mdj'

function New-Id {
  $bytes = New-Object byte[] 12
  [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
  return 'AAAAAA' + [Convert]::ToBase64String($bytes).TrimEnd('=')
}

$id = @{
  project = New-Id
  model = New-Id
  pkgConfig = New-Id
  pkgModelo = New-Id
  pkgServicio = New-Id
  pkgReporte = New-Id
  pkgWeb = New-Id
  diagClases = New-Id
  diagSeq = New-Id
  diagPkg = New-Id
}

function New-Class($name, $parentId, $stereotype, $attrs, $ops) {
  $cid = New-Id
  $attributes = @()
  foreach ($a in $attrs) {
    $attributes += [ordered]@{
      _type = 'UMLAttribute'
      _id = (New-Id)
      _parent = @{ '$ref' = $cid }
      name = $a
      visibility = 'private'
      type = ''
    }
  }
  $operations = @()
  foreach ($o in $ops) {
    $operations += [ordered]@{
      _type = 'UMLOperation'
      _id = (New-Id)
      _parent = @{ '$ref' = $cid }
      name = $o
      visibility = 'public'
    }
  }
  $cls = [ordered]@{
    _type = 'UMLClass'
    _id = $cid
    _parent = @{ '$ref' = $parentId }
    name = $name
    visibility = 'public'
    isAbstract = $false
    attributes = $attributes
    operations = $operations
  }
  if ($stereotype) { $cls.stereotype = $stereotype }
  return @{ id = $cid; obj = $cls }
}

function New-Interface($name, $parentId, $ops) {
  $cid = New-Id
  $operations = @()
  foreach ($o in $ops) {
    $operations += [ordered]@{
      _type = 'UMLOperation'
      _id = (New-Id)
      _parent = @{ '$ref' = $cid }
      name = $o
      visibility = 'public'
    }
  }
  return @{
    id = $cid
    obj = [ordered]@{
      _type = 'UMLInterface'
      _id = $cid
      _parent = @{ '$ref' = $parentId }
      name = $name
      visibility = 'public'
      operations = $operations
    }
  }
}

function New-Enum($name, $parentId, $lits) {
  $cid = New-Id
  $literals = @()
  foreach ($l in $lits) {
    $literals += [ordered]@{
      _type = 'UMLEnumerationLiteral'
      _id = (New-Id)
      _parent = @{ '$ref' = $cid }
      name = $l
    }
  }
  return @{
    id = $cid
    obj = [ordered]@{
      _type = 'UMLEnumeration'
      _id = $cid
      _parent = @{ '$ref' = $parentId }
      name = $name
      literals = $literals
    }
  }
}

function New-Assoc($name, $end1Class, $end2Class, $end1Agg, $end2Agg, $parentId) {
  $aid = New-Id
  $e1 = New-Id
  $e2 = New-Id
  return [ordered]@{
    _type = 'UMLAssociation'
    _id = $aid
    _parent = @{ '$ref' = $parentId }
    name = $name
    end1 = [ordered]@{
      _type = 'UMLAssociationEnd'
      _id = $e1
      _parent = @{ '$ref' = $aid }
      reference = @{ '$ref' = $end1Class }
      aggregation = $end1Agg
      multiplicity = '1'
      navigable = 'navigable'
    }
    end2 = [ordered]@{
      _type = 'UMLAssociationEnd'
      _id = $e2
      _parent = @{ '$ref' = $aid }
      reference = @{ '$ref' = $end2Class }
      aggregation = $end2Agg
      multiplicity = '*'
      navigable = 'navigable'
    }
  }
}

function New-Dep($client, $supplier, $parentId, $name) {
  return [ordered]@{
    _type = 'UMLDependency'
    _id = (New-Id)
    _parent = @{ '$ref' = $parentId }
    name = $name
    source = @{ '$ref' = $client }
    target = @{ '$ref' = $supplier }
  }
}

function New-Generalization($source, $target, $parentId) {
  return [ordered]@{
    _type = 'UMLGeneralization'
    _id = (New-Id)
    _parent = @{ '$ref' = $parentId }
    source = @{ '$ref' = $source }
    target = @{ '$ref' = $target }
  }
}

function New-Realization($source, $target, $parentId) {
  return [ordered]@{
    _type = 'UMLInterfaceRealization'
    _id = (New-Id)
    _parent = @{ '$ref' = $parentId }
    source = @{ '$ref' = $source }
    target = @{ '$ref' = $target }
  }
}

function New-ClassView($modelId, $left, $top, $w, $h, $parentDiag) {
  return [ordered]@{
    _type = 'UMLClassView'
    _id = (New-Id)
    _parent = @{ '$ref' = $parentDiag }
    model = @{ '$ref' = $modelId }
    left = $left
    top = $top
    width = $w
    height = $h
  }
}

function New-IfaceView($modelId, $left, $top, $w, $h, $parentDiag) {
  return [ordered]@{
    _type = 'UMLInterfaceView'
    _id = (New-Id)
    _parent = @{ '$ref' = $parentDiag }
    model = @{ '$ref' = $modelId }
    left = $left
    top = $top
    width = $w
    height = $h
  }
}

function New-EnumView($modelId, $left, $top, $w, $h, $parentDiag) {
  return [ordered]@{
    _type = 'UMLEnumerationView'
    _id = (New-Id)
    _parent = @{ '$ref' = $parentDiag }
    model = @{ '$ref' = $modelId }
    left = $left
    top = $top
    width = $w
    height = $h
  }
}

# --- Clases ---
$cfg = New-Class 'ConfiguracionGlobal' $id.pkgConfig 'singleton' @(
  'monedaCorporativa', 'tasasAEur', 'filiales'
) @('getInstancia()', 'convertirAEur()', 'registrarFilial()', 'formatearMonto()')

$prod = New-Class 'Producto' $id.pkgModelo 'record' @('codigo', 'nombre', 'costoImportacionEur', 'stockInicial') @('gastoTotalEur()')
$venta = New-Class 'Venta' $id.pkgModelo 'record' @('numeroFactura', 'pais', 'cantidad', 'precioUnitarioEur') @('totalEur()', 'costoEur()')
$cat = New-Enum 'Categoria' $id.pkgModelo @('LAPTOP', 'SMARTPHONE', 'ACCESORIO', 'REDES')
$pago = New-Enum 'MetodoPago' $id.pkgModelo @('EFECTIVO', 'TARJETA', 'TRANSFERENCIA')

$inv = New-Class 'Inventario' $id.pkgServicio '' @('stockPorFilial') @('agregar()', 'stock()', 'descontar()')
$reg = New-Class 'RegistroProductos' $id.pkgServicio '' @() @('registrar()', 'buscar()', 'listar()')
$sv = New-Class 'ServicioVentas' $id.pkgServicio '' @() @('registrar()', 'listar()')

$comp = New-Interface 'ComponenteReporte' $id.pkgReporte @('render()', 'copiar()')
$sec = New-Class 'Seccion' $id.pkgReporte '' @('titulo', 'hijos') @('agregar()', 'render()', 'copiar()')
$tab = New-Class 'Tabla' $id.pkgReporte '' @('columnas', 'filas') @('render()', 'copiar()')
$par = New-Class 'Parrafo' $id.pkgReporte '' @('texto') @('render()', 'copiar()')
$graf = New-Class 'GraficoBarras' $id.pkgReporte '' @('datos') @('render()', 'copiar()')

$doc = New-Interface 'DocumentoReporte' $id.pkgReporte @('contenido()')
$rep = New-Class 'Reporte' $id.pkgReporte 'prototype' @('tipo', 'titulo', 'raiz') @('clonar()', 'contenido()')
$plant = New-Class 'PlantillasReporte' $id.pkgReporte '' @('prototipos') @('clonar()')
$build = New-Class 'ReporteBuilder' $id.pkgReporte 'builder' @() @('conEncabezado()', 'conSeccionIngresos()', 'conTablaVentas()', 'conConclusiones()', 'build()')
$dec = New-Class 'DecoradorReporte' $id.pkgReporte 'decorator' @('envuelto') @('contenido()')
$dec.obj.isAbstract = $true
$agua = New-Class 'MarcaDeAgua' $id.pkgReporte '' @('texto') @('contenido()')
$firma = New-Class 'FirmaDigital' $id.pkgReporte '' @('firmante', 'fechaFirma') @('contenido()')
$facade = New-Class 'GeneradorReportesFacade' $id.pkgReporte 'facade' @() @('generarReporteMensual()', 'generarReporteTrimestral()', 'generarReporteAnual()')

$cIni = New-Class 'InicioController' $id.pkgWeb '' @() @('inicio()')
$cProd = New-Class 'ProductoController' $id.pkgWeb '' @() @('listar()', 'registrar()')
$cVen = New-Class 'VentaController' $id.pkgWeb '' @() @('listar()', 'registrar()')
$cRep = New-Class 'ReporteController' $id.pkgWeb '' @() @('formulario()', 'generar()', 'descargar()')
$cCfg = New-Class 'ConfiguracionController' $id.pkgWeb '' @() @('ver()')

$elementosModelo = @(
  # Paquetes
  [ordered]@{ _type='UMLPackage'; _id=$id.pkgConfig; _parent=@{ '$ref'=$id.model }; name='serf.config'; ownedElements=@($cfg.obj) },
  [ordered]@{ _type='UMLPackage'; _id=$id.pkgModelo; _parent=@{ '$ref'=$id.model }; name='serf.modelo'; ownedElements=@($prod.obj,$venta.obj,$cat.obj,$pago.obj) },
  [ordered]@{ _type='UMLPackage'; _id=$id.pkgServicio; _parent=@{ '$ref'=$id.model }; name='serf.servicio'; ownedElements=@($inv.obj,$reg.obj,$sv.obj) },
  [ordered]@{ _type='UMLPackage'; _id=$id.pkgReporte; _parent=@{ '$ref'=$id.model }; name='serf.reporte'; ownedElements=@(
      $comp.obj,$sec.obj,$tab.obj,$par.obj,$graf.obj,$doc.obj,$rep.obj,$plant.obj,$build.obj,$dec.obj,$agua.obj,$firma.obj,$facade.obj
    ) },
  [ordered]@{ _type='UMLPackage'; _id=$id.pkgWeb; _parent=@{ '$ref'=$id.model }; name='serf.web'; ownedElements=@($cIni.obj,$cProd.obj,$cVen.obj,$cRep.obj,$cCfg.obj) }
)

# Relaciones a nivel Model
$rels = @(
  (New-Assoc 'stock' $reg.id $inv.id 'none' 'none' $id.model),
  (New-Assoc 'stock' $sv.id $inv.id 'none' 'none' $id.model),
  (New-Assoc 'productos' $reg.id $prod.id 'none' 'none' $id.model),
  (New-Assoc 'ventas' $sv.id $venta.id 'none' 'none' $id.model),
  (New-Assoc 'hijos' $sec.id $comp.id 'composite' 'none' $id.model),
  (New-Assoc 'prototipos' $plant.id $rep.id 'shared' 'none' $id.model),
  (New-Assoc 'envuelto' $dec.id $doc.id 'shared' 'none' $id.model),
  (New-Assoc 'raiz' $rep.id $sec.id 'composite' 'none' $id.model),
  (New-Realization $sec.id $comp.id $id.model),
  (New-Realization $tab.id $comp.id $id.model),
  (New-Realization $par.id $comp.id $id.model),
  (New-Realization $graf.id $comp.id $id.model),
  (New-Realization $rep.id $doc.id $id.model),
  (New-Realization $dec.id $doc.id $id.model),
  (New-Generalization $agua.id $dec.id $id.model),
  (New-Generalization $firma.id $dec.id $id.model),
  (New-Dep $reg.id $cfg.id $id.model 'usa'),
  (New-Dep $sv.id $cfg.id $id.model 'usa'),
  (New-Dep $build.id $cfg.id $id.model 'usa'),
  (New-Dep $facade.id $plant.id $id.model ''),
  (New-Dep $facade.id $build.id $id.model ''),
  (New-Dep $facade.id $agua.id $id.model ''),
  (New-Dep $facade.id $firma.id $id.model ''),
  (New-Dep $cRep.id $facade.id $id.model ''),
  (New-Dep $cProd.id $reg.id $id.model ''),
  (New-Dep $cVen.id $sv.id $id.model '')
)

# Diagrama de clases — vistas
$views = @(
  (New-ClassView $cfg.id 40 40 200 120 $id.diagClases),
  (New-ClassView $reg.id 40 220 180 100 $id.diagClases),
  (New-ClassView $sv.id 260 220 180 100 $id.diagClases),
  (New-ClassView $inv.id 150 360 160 100 $id.diagClases),
  (New-ClassView $prod.id 480 40 160 100 $id.diagClases),
  (New-ClassView $venta.id 480 180 160 100 $id.diagClases),
  (New-EnumView $cat.id 700 40 140 100 $id.diagClases),
  (New-EnumView $pago.id 700 180 140 100 $id.diagClases),
  (New-IfaceView $comp.id 40 520 160 80 $id.diagClases),
  (New-ClassView $sec.id 40 640 140 90 $id.diagClases),
  (New-ClassView $tab.id 220 640 120 80 $id.diagClases),
  (New-ClassView $par.id 360 640 120 80 $id.diagClases),
  (New-ClassView $graf.id 500 640 140 80 $id.diagClases),
  (New-IfaceView $doc.id 700 520 160 70 $id.diagClases),
  (New-ClassView $rep.id 700 620 150 100 $id.diagClases),
  (New-ClassView $plant.id 900 520 160 80 $id.diagClases),
  (New-ClassView $build.id 900 640 180 110 $id.diagClases),
  (New-ClassView $dec.id 1100 520 160 80 $id.diagClases),
  (New-ClassView $agua.id 1100 640 140 70 $id.diagClases),
  (New-ClassView $firma.id 1260 640 140 80 $id.diagClases),
  (New-ClassView $facade.id 900 360 220 100 $id.diagClases),
  (New-ClassView $cRep.id 900 200 180 80 $id.diagClases),
  (New-ClassView $cProd.id 40 120 160 70 $id.diagClases),
  (New-ClassView $cVen.id 260 120 160 70 $id.diagClases)
)

$diagClases = [ordered]@{
  _type = 'UMLClassDiagram'
  _id = $id.diagClases
  _parent = @{ '$ref' = $id.model }
  name = 'Clases-Dominio-y-Reportes'
  defaultDiagram = $true
  ownedViews = $views
}

# Diagrama de secuencia
$lifelines = @()
$msgIds = @()
$actorId = New-Id
$userLL = New-Id
$ctrlLL = New-Id
$facLL = New-Id
$plantLL = New-Id
$buildLL = New-Id
$cfgLL = New-Id
$decLL = New-Id

$seqElements = @(
  [ordered]@{ _type='UMLActor'; _id=$actorId; _parent=@{ '$ref'=$id.diagSeq }; name='Usuario' },
  [ordered]@{ _type='UMLLifeline'; _id=$userLL; _parent=@{ '$ref'=$id.diagSeq }; name='Usuario'; represent = @{ '$ref'=$actorId } },
  [ordered]@{ _type='UMLLifeline'; _id=$ctrlLL; _parent=@{ '$ref'=$id.diagSeq }; name='ReporteController'; represent = @{ '$ref'=$cRep.id } },
  [ordered]@{ _type='UMLLifeline'; _id=$facLL; _parent=@{ '$ref'=$id.diagSeq }; name='Facade'; represent = @{ '$ref'=$facade.id } },
  [ordered]@{ _type='UMLLifeline'; _id=$plantLL; _parent=@{ '$ref'=$id.diagSeq }; name='PlantillasReporte'; represent = @{ '$ref'=$plant.id } },
  [ordered]@{ _type='UMLLifeline'; _id=$buildLL; _parent=@{ '$ref'=$id.diagSeq }; name='ReporteBuilder'; represent = @{ '$ref'=$build.id } },
  [ordered]@{ _type='UMLLifeline'; _id=$cfgLL; _parent=@{ '$ref'=$id.diagSeq }; name='ConfiguracionGlobal'; represent = @{ '$ref'=$cfg.id } },
  [ordered]@{ _type='UMLLifeline'; _id=$decLL; _parent=@{ '$ref'=$id.diagSeq }; name='Decorators'; represent = @{ '$ref'=$firma.id } }
)

function New-Msg($name, $from, $to, $parent, $y) {
  $mid = New-Id
  return [ordered]@{
    _type = 'UMLMessage'
    _id = $mid
    _parent = @{ '$ref' = $parent }
    name = $name
    source = @{ '$ref' = $from }
    target = @{ '$ref' = $to }
    messageSort = 'synchCall'
  }, [ordered]@{
    _type = 'UMLMessageView'
    _id = (New-Id)
    _parent = @{ '$ref' = $parent }
    model = @{ '$ref' = $mid }
    y = $y
  }
}

$seqViews = @(
  [ordered]@{ _type='UMLActorView'; _id=(New-Id); _parent=@{ '$ref'=$id.diagSeq }; model=@{ '$ref'=$actorId }; left=40; top=20; width=50; height=70 },
  [ordered]@{ _type='UMLLifelineView'; _id=(New-Id); _parent=@{ '$ref'=$id.diagSeq }; model=@{ '$ref'=$userLL }; left=40; top=100; width=50; height=360 },
  [ordered]@{ _type='UMLLifelineView'; _id=(New-Id); _parent=@{ '$ref'=$id.diagSeq }; model=@{ '$ref'=$ctrlLL }; left=160; top=100; width=80; height=360 },
  [ordered]@{ _type='UMLLifelineView'; _id=(New-Id); _parent=@{ '$ref'=$id.diagSeq }; model=@{ '$ref'=$facLL }; left=300; top=100; width=80; height=360 },
  [ordered]@{ _type='UMLLifelineView'; _id=(New-Id); _parent=@{ '$ref'=$id.diagSeq }; model=@{ '$ref'=$plantLL }; left=440; top=100; width=100; height=360 },
  [ordered]@{ _type='UMLLifelineView'; _id=(New-Id); _parent=@{ '$ref'=$id.diagSeq }; model=@{ '$ref'=$buildLL }; left=600; top=100; width=100; height=360 },
  [ordered]@{ _type='UMLLifelineView'; _id=(New-Id); _parent=@{ '$ref'=$id.diagSeq }; model=@{ '$ref'=$cfgLL }; left=760; top=100; width=120; height=360 },
  [ordered]@{ _type='UMLLifelineView'; _id=(New-Id); _parent=@{ '$ref'=$id.diagSeq }; model=@{ '$ref'=$decLL }; left=940; top=100; width=80; height=360 }
)

$msgs = @()
$pairs = @(
  @('generar(MENSUAL)', $userLL, $ctrlLL, 140),
  @('generarReporteMensual()', $ctrlLL, $facLL, 180),
  @('clonar(MENSUAL)', $facLL, $plantLL, 220),
  @('conEncabezado...build()', $facLL, $buildLL, 260),
  @('formatearMonto / tasas', $buildLL, $cfgLL, 300),
  @('MarcaDeAgua + FirmaDigital', $facLL, $decLL, 340),
  @('reporte firmado', $facLL, $ctrlLL, 380)
)
foreach ($p in $pairs) {
  $m = New-Msg $p[0] $p[1] $p[2] $id.diagSeq $p[3]
  $msgs += $m[0]
  $seqViews += $m[1]
}

$diagSeq = [ordered]@{
  _type = 'UMLSequenceDiagram'
  _id = $id.diagSeq
  _parent = @{ '$ref' = $id.model }
  name = 'Secuencia-Reporte-Mensual'
  ownedElements = $seqElements + $msgs
  ownedViews = $seqViews
}

# Diagrama de paquetes
$pkgViews = @(
  [ordered]@{ _type='UMLPackageView'; _id=(New-Id); _parent=@{ '$ref'=$id.diagPkg }; model=@{ '$ref'=$id.pkgWeb }; left=40; top=40; width=180; height=80 },
  [ordered]@{ _type='UMLPackageView'; _id=(New-Id); _parent=@{ '$ref'=$id.diagPkg }; model=@{ '$ref'=$id.pkgServicio }; left=40; top=160; width=180; height=80 },
  [ordered]@{ _type='UMLPackageView'; _id=(New-Id); _parent=@{ '$ref'=$id.diagPkg }; model=@{ '$ref'=$id.pkgReporte }; left=280; top=160; width=180; height=80 },
  [ordered]@{ _type='UMLPackageView'; _id=(New-Id); _parent=@{ '$ref'=$id.diagPkg }; model=@{ '$ref'=$id.pkgConfig }; left=160; top=280; width=180; height=80 },
  [ordered]@{ _type='UMLPackageView'; _id=(New-Id); _parent=@{ '$ref'=$id.diagPkg }; model=@{ '$ref'=$id.pkgModelo }; left=400; top=280; width=180; height=80 }
)
$diagPkg = [ordered]@{
  _type = 'UMLPackageDiagram'
  _id = $id.diagPkg
  _parent = @{ '$ref' = $id.model }
  name = 'Arquitectura-Paquetes'
  ownedViews = $pkgViews
}

$modelOwned = $elementosModelo + $rels + @($diagClases, $diagSeq, $diagPkg)

$project = [ordered]@{
  _type = 'Project'
  _id = $id.project
  name = 'SERF-FinanCorp'
  ownedElements = @(
    [ordered]@{
      _type = 'UMLModel'
      _id = $id.model
      _parent = @{ '$ref' = $id.project }
      name = 'Model'
      ownedElements = $modelOwned
    }
  )
}

$json = $project | ConvertTo-Json -Depth 40 -Compress:$false
# ConvertTo-Json escapes $ref incorrectly sometimes — fix "$ref"
$json = $json -replace '"\\\$ref"', '"$ref"'
$json = $json -replace '"\$ref"', '"$ref"'
[IO.File]::WriteAllText($out, $json, (New-Object Text.UTF8Encoding $false))
Write-Host "Generado: $out ($([math]::Round((Get-Item $out).Length/1KB)) KB)"
