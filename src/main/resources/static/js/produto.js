document.addEventListener('DOMContentLoaded', () => {
    const fotoInput = document.getElementById('foto');
    if (!fotoInput) return;

    fotoInput.addEventListener('change', function () {
        const file = this.files[0];
        if (!file) return;

        if (file.size > 2 * 1024 * 1024) {
            alert('A imagem deve ter no máximo 2 MB.');
            this.value = '';
            return;
        }

        const preview = document.getElementById('fotoPreview') || document.createElement('img');
        preview.id = 'fotoPreview';
        preview.className = 'photo-preview';
        preview.alt = 'Prévia da foto do produto';
        preview.src = URL.createObjectURL(file);

        this.parentElement.insertBefore(preview, this);

        const cameraIcon = this.parentElement.querySelector('.fa-camera');
        if (cameraIcon) {
            cameraIcon.remove();
        }
    });
});
