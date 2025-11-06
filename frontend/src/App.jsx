import { useEffect, useMemo, useRef, useState } from 'react'
import Map from 'ol/Map'
import View from 'ol/View'
import TileLayer from 'ol/layer/Tile'
import OSM from 'ol/source/OSM'
import 'ol/ol.css'

import {
  AppBar,
  Toolbar,
  Typography,
  Drawer,
  List,
  ListItemButton,
  ListItemIcon,
  ListItemText,
  Box,
  Container,
  Grid,
  Paper,
  Button,
  TextField,
  Select,
  MenuItem,
  InputLabel,
  FormControl,
  Snackbar,
  Alert,
  Chip,
  Stack,
  Divider,
  Card,
  CardHeader,
  CardContent,
  Table,
  TableHead,
  TableRow,
  TableCell,
  TableBody
} from '@mui/material'

import DashboardIcon from '@mui/icons-material/Dashboard'
import MapIcon from '@mui/icons-material/Map'
import LayersIcon from '@mui/icons-material/Layers'
import UploadIcon from '@mui/icons-material/CloudUpload'
import PlayArrowIcon from '@mui/icons-material/PlayArrow'
import HealthAndSafetyIcon from '@mui/icons-material/HealthAndSafety'
import RefreshIcon from '@mui/icons-material/Refresh'

const drawerWidth = 260

function App() {
  const mapRef = useRef(null)
  const mapInstanceRef = useRef(null)

  const [nav, setNav] = useState('dashboard')
  const [springHealth, setSpringHealth] = useState(null)
  const [fastApiHealth, setFastApiHealth] = useState(null)

  const [name, setName] = useState('')
  const [description, setDescription] = useState('')
  const [geojson, setGeojson] = useState('')
  const [aoiResult, setAoiResult] = useState(null)
  const [aois, setAois] = useState([])
  const [errorMsg, setErrorMsg] = useState('')
  const [successMsg, setSuccessMsg] = useState('')

  useEffect(() => {
    if (!mapRef.current || mapInstanceRef.current) return
    const map = new Map({
      target: mapRef.current,
      layers: [
        new TileLayer({ source: new OSM() })
      ],
      view: new View({ center: [0, 0], zoom: 2 })
    })
    mapInstanceRef.current = map
    return () => map.setTarget(null)
  }, [])

  const checkHealth = async () => {
    try {
      const [s, f] = await Promise.all([
        fetch('/api/health').then(r => r.json()).catch(() => ({ status: 'ERROR' })),
        fetch('/ml/health').then(r => r.json()).catch(() => ({ status: 'ERROR' })),
      ])
      setSpringHealth(s)
      setFastApiHealth(f)
    } catch {}
  }

  const submitAoi = async () => {
    setErrorMsg('')
    setSuccessMsg('')
    setAoiResult(null)
    try {
      const geometry = JSON.parse(geojson)
      const body = { name, description, geometry }
      const res = await fetch('/api/aoi', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) })
      const data = await res.json()
      if (!res.ok || data.status !== 'success') throw new Error(data.message || 'Failed to create AOI')
      setAoiResult(data)
      setSuccessMsg('AOI created')
      setName(''); setDescription(''); setGeojson('')
      await fetchAois()
    } catch (e) {
      setErrorMsg(e.message || 'Invalid GeoJSON')
    }
  }

  const fetchAois = async () => {
    try {
      const res = await fetch('/api/aoi')
      const data = await res.json()
      if (res.ok && data.status === 'success') setAois(data.data)
    } catch {}
  }

  const handleUpload = async () => {
    setErrorMsg(''); setSuccessMsg('')
    const aoiId = document.getElementById('aoiSelect')?.value
    const date = document.getElementById('capDate')?.value
    const fileInput = document.getElementById('imgFile')
    if (!aoiId || !date || !fileInput?.files[0]) { setErrorMsg('Select AOI, date and file'); return }
    const fd = new FormData()
    fd.append('aoiId', aoiId)
    fd.append('capture_date', date)
    fd.append('file', fileInput.files[0])
    try {
      const r1 = await fetch('/ml/ingest', { method: 'POST', body: fd })
      const meta = await r1.json()
      if (!r1.ok) throw new Error(meta.message || 'Ingest failed')
      const body = { aoiId: Number(aoiId), captureDate: date, filePath: meta.file_path, source: 'LISS-4', cloudCover: null, bbox: meta.bbox }
      const r2 = await fetch('/api/image', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) })
      const data = await r2.json()
      if (!r2.ok || data.status !== 'success') throw new Error(data.message || 'Register failed')
      setSuccessMsg('Imagery ingested and registered')
      setAoiResult(data)
    } catch (e) {
      setErrorMsg(e.message)
    }
  }

  const runNdvi = async () => {
    setErrorMsg(''); setSuccessMsg('')
    const aoiIdSel = document.getElementById('aoiSelect')
    const aoiId = aoiIdSel && aoiIdSel.value ? Number(aoiIdSel.value) : (aois[0]?.id || 1)
    const beforeId = Number(document.getElementById('beforeId')?.value)
    const afterId = Number(document.getElementById('afterId')?.value)
    try {
      const r = await fetch('/api/process/change', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ aoiId, beforeImageId: beforeId, afterImageId: afterId }) })
      const data = await r.json()
      if (!r.ok || data.status !== 'success') throw new Error(data.message || 'Processing failed')
      setSuccessMsg('NDVI change detection completed')
      setAoiResult(data)
    } catch (e) {
      setErrorMsg(e.message)
    }
  }

  const HealthChips = () => (
    <Stack direction="row" spacing={1} alignItems="center">
      <Chip icon={<HealthAndSafetyIcon />} color={springHealth?.status === 'OK' ? 'success' : 'warning'} label={`Spring: ${springHealth?.status || '—'}`} variant="filled" />
      <Chip icon={<HealthAndSafetyIcon />} color={fastApiHealth?.status === 'OK' ? 'success' : 'warning'} label={`FastAPI: ${fastApiHealth?.status || '—'}`} variant="filled" />
      <Button size="small" startIcon={<RefreshIcon />} onClick={checkHealth} variant="outlined">Refresh</Button>
    </Stack>
  )

  const NavList = () => (
    <List>
      <ListItemButton selected={nav==='dashboard'} onClick={() => setNav('dashboard')}>
        <ListItemIcon><DashboardIcon /></ListItemIcon>
        <ListItemText primary="Dashboard" />
      </ListItemButton>
      <ListItemButton selected={nav==='aois'} onClick={() => setNav('aois')}>
        <ListItemIcon><LayersIcon /></ListItemIcon>
        <ListItemText primary="AOIs" />
      </ListItemButton>
      <ListItemButton selected={nav==='imagery'} onClick={() => setNav('imagery')}>
        <ListItemIcon><UploadIcon /></ListItemIcon>
        <ListItemText primary="Imagery" />
      </ListItemButton>
      <ListItemButton selected={nav==='processing'} onClick={() => setNav('processing')}>
        <ListItemIcon><PlayArrowIcon /></ListItemIcon>
        <ListItemText primary="Processing" />
      </ListItemButton>
      <ListItemButton selected={nav==='map'} onClick={() => setNav('map')}>
        <ListItemIcon><MapIcon /></ListItemIcon>
        <ListItemText primary="Map" />
      </ListItemButton>
    </List>
  )

  return (
    <Box sx={{ display: 'flex' }}>
      <AppBar position="fixed" sx={{ zIndex: (t) => t.zIndex.drawer + 1 }}>
        <Toolbar>
          <Typography variant="h6" sx={{ flexGrow: 1 }}>LISS‑4 Change Detection</Typography>
          <HealthChips />
        </Toolbar>
      </AppBar>

      <Drawer variant="permanent" sx={{ width: drawerWidth, [`& .MuiDrawer-paper`]: { width: drawerWidth, boxSizing: 'border-box' } }}>
        <Toolbar />
        <NavList />
        <Box sx={{ flexGrow: 1 }} />
        <Box sx={{ p: 2 }}>
          <Typography variant="caption" color="text.secondary">GeoServer: http://localhost:8081</Typography>
        </Box>
      </Drawer>

      <Box component="main" sx={{ flexGrow: 1, p: 3 }}>
        <Toolbar />
        <Container maxWidth="xl">
          {nav === 'dashboard' && (
            <Grid container spacing={3}>
              <Grid item xs={12} md={6}>
                <Card>
                  <CardHeader title="Service Health" subheader="Backend status" />
                  <CardContent>
                    <Stack direction="row" spacing={2}>
                      <HealthChips />
                    </Stack>
                  </CardContent>
                </Card>
              </Grid>
              <Grid item xs={12} md={6}>
                <Card>
                  <CardHeader title="Quick Actions" />
                  <CardContent>
                    <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2}>
                      <Button variant="contained" onClick={fetchAois}>Load AOIs</Button>
                      <Button variant="outlined" onClick={() => setNav('imagery')}>Upload Imagery</Button>
                      <Button variant="outlined" onClick={() => setNav('processing')}>Run NDVI</Button>
                    </Stack>
                  </CardContent>
                </Card>
              </Grid>
              <Grid item xs={12}>
                <Paper sx={{ p: 2 }}>
                  <Typography variant="h6" gutterBottom>Overview Map</Typography>
                  <Box ref={mapRef} sx={{ height: 420, borderRadius: 1, overflow: 'hidden' }} />
                </Paper>
              </Grid>
            </Grid>
          )}

          {nav === 'aois' && (
            <Grid container spacing={3}>
              <Grid item xs={12} md={5}>
                <Paper sx={{ p: 2 }}>
                  <Typography variant="h6" gutterBottom>Create AOI</Typography>
                  <Stack spacing={2}>
                    <TextField label="Name" value={name} onChange={e => setName(e.target.value)} fullWidth />
                    <TextField label="Description" value={description} onChange={e => setDescription(e.target.value)} fullWidth />
                    <TextField label="GeoJSON Polygon" value={geojson} onChange={e => setGeojson(e.target.value)} fullWidth multiline minRows={6} placeholder='{"type":"Polygon","coordinates":[[[77.0,28.6],[77.1,28.6],[77.1,28.7],[77.0,28.7],[77.0,28.6]]]}' />
                    <Stack direction="row" spacing={2}>
                      <Button variant="contained" onClick={submitAoi}>Submit</Button>
                      <Button variant="outlined" onClick={() => { setName(''); setDescription(''); setGeojson('') }}>Reset</Button>
                    </Stack>
                  </Stack>
                </Paper>
              </Grid>
              <Grid item xs={12} md={7}>
                <Paper sx={{ p: 2 }}>
                  <Stack direction="row" justifyContent="space-between" alignItems="center" sx={{ mb: 1 }}>
                    <Typography variant="h6">AOIs</Typography>
                    <Button startIcon={<RefreshIcon />} onClick={fetchAois}>Refresh</Button>
                  </Stack>
                  <Table size="small">
                    <TableHead>
                      <TableRow>
                        <TableCell>ID</TableCell>
                        <TableCell>Name</TableCell>
                        <TableCell>Description</TableCell>
                      </TableRow>
                    </TableHead>
                    <TableBody>
                      {aois.map((a) => (
                        <TableRow key={a.id} hover>
                          <TableCell>{a.id}</TableCell>
                          <TableCell>{a.name}</TableCell>
                          <TableCell>{a.description}</TableCell>
                        </TableRow>
                      ))}
                    </TableBody>
                  </Table>
                </Paper>
              </Grid>
            </Grid>
          )}

          {nav === 'imagery' && (
            <Paper sx={{ p: 2 }}>
              <Typography variant="h6" gutterBottom>Imagery Upload</Typography>
              <Grid container spacing={2}>
                <Grid item xs={12} md={4}>
                  <FormControl fullWidth>
                    <InputLabel id="aoi-label">AOI</InputLabel>
                    <Select labelId="aoi-label" label="AOI" defaultValue="" id="aoiSelect">
                      {aois.map(a => (
                        <MenuItem key={a.id} value={a.id}>{a.name} (#{a.id})</MenuItem>
                      ))}
                    </Select>
                  </FormControl>
                </Grid>
                <Grid item xs={12} md={4}>
                  <TextField id="capDate" label="Capture Date" type="date" fullWidth InputLabelProps={{ shrink: true }} />
                </Grid>
                <Grid item xs={12} md={4}>
                  <Button component="label" fullWidth variant="outlined" startIcon={<UploadIcon />}>
                    Select GeoTIFF
                    <input hidden id="imgFile" type="file" accept=".tif,.tiff" />
                  </Button>
                </Grid>
                <Grid item xs={12}>
                  <Button variant="contained" startIcon={<UploadIcon />} onClick={handleUpload}>Upload</Button>
                </Grid>
              </Grid>
            </Paper>
          )}

          {nav === 'processing' && (
            <Paper sx={{ p: 2 }}>
              <Typography variant="h6" gutterBottom>Run Change Detection (NDVI)</Typography>
              <Grid container spacing={2}>
                <Grid item xs={12} md={4}>
                  <FormControl fullWidth>
                    <InputLabel id="aoi-label-2">AOI</InputLabel>
                    <Select labelId="aoi-label-2" label="AOI" defaultValue="" id="aoiSelect">
                      {aois.map(a => (
                        <MenuItem key={a.id} value={a.id}>{a.name} (#{a.id})</MenuItem>
                      ))}
                    </Select>
                  </FormControl>
                </Grid>
                <Grid item xs={12} md={4}>
                  <TextField id="beforeId" label="Before Image ID" type="number" fullWidth />
                </Grid>
                <Grid item xs={12} md={4}>
                  <TextField id="afterId" label="After Image ID" type="number" fullWidth />
                </Grid>
                <Grid item xs={12}>
                  <Button variant="contained" startIcon={<PlayArrowIcon />} onClick={runNdvi}>Run NDVI Diff</Button>
                </Grid>
              </Grid>
            </Paper>
          )}

          {nav === 'map' && (
            <Paper sx={{ p: 2 }}>
              <Typography variant="h6" gutterBottom>Map</Typography>
              <Box ref={mapRef} sx={{ height: 600, borderRadius: 1, overflow: 'hidden' }} />
            </Paper>
          )}
        </Container>
      </Box>

      <Snackbar open={!!errorMsg} autoHideDuration={6000} onClose={() => setErrorMsg('')}>
        <Alert onClose={() => setErrorMsg('')} severity="error" sx={{ width: '100%' }}>{errorMsg}</Alert>
      </Snackbar>
      <Snackbar open={!!successMsg} autoHideDuration={4000} onClose={() => setSuccessMsg('')}>
        <Alert onClose={() => setSuccessMsg('')} severity="success" sx={{ width: '100%' }}>{successMsg}</Alert>
      </Snackbar>
    </Box>
  )
}

export default App
