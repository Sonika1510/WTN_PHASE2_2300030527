const fs = require('node:fs');
const path = require('node:path');
const { Buffer } = require('node:buffer');

async function showNodeConcepts() {
  console.log('1. Node modules: node:fs, node:path, and node:buffer are built-in modules.');
  console.log('2. npm: package.json defines the start and concepts scripts for npm run.');

  const sample = Buffer.from('Student data travels as bytes.', 'utf8');
  console.log(`3. Buffer: ${sample.length} bytes; decoded text: "${sample.toString('utf8')}"`);

  const filePath = path.join(__dirname, 'students.json');
  const fileInfo = await fs.promises.stat(filePath);
  console.log(`4. File system: students.json is ${fileInfo.size} bytes.`);

  console.log('5. Stream: reading students.json in chunks:');
  const fileStream = fs.createReadStream(filePath, { encoding: 'utf8', highWaterMark: 96 });
  for await (const chunk of fileStream) {
    console.log(`   received a ${Buffer.byteLength(chunk, 'utf8')} byte chunk`);
  }
  console.log('   stream finished.');
}

showNodeConcepts().catch((error) => {
  console.error('Could not run the Node concepts demo:', error.message);
  process.exitCode = 1;
});
